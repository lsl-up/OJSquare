package com.lsl.lsljudgeservice.judge;

import cn.hutool.json.JSONUtil;

import com.lsl.lslcommon.common.ErrorCode;
import com.lsl.lslcommon.exception.BusinessException;
import com.lsl.lsljudgeservice.judge.codesandbox.CodeSandbox;
import com.lsl.lsljudgeservice.judge.codesandbox.CodeSandboxFactory;
import com.lsl.lsljudgeservice.judge.codesandbox.CodeSandboxProxy;
import com.lsl.lsljudgeservice.judge.strategy.JudgeContext;
import com.lsl.lslserviceclient.api.QuestionDubboService;
import com.lsl.model.codesandbox.ExecuteCodeRequest;
import com.lsl.model.codesandbox.ExecuteCodeResponse;
import com.lsl.model.codesandbox.JudgeInfo;
import com.lsl.model.dto.question.JudgeCase;
import com.lsl.model.entity.Question;
import com.lsl.model.entity.QuestionSubmit;
import com.lsl.model.enums.QuestionSubmitStatusEnum;
import io.micrometer.core.instrument.MeterRegistry;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class JudgeServiceImpl implements JudgeService {


    @DubboReference(
            version = "1.0.0",
            timeout = 10000,
            check = false,
            providedBy = "lsl-question-service-dubbo"
    )
    private QuestionDubboService questionDubboService;


    @Resource
    private JudgeManager judgeManager;

    @Resource
    private MeterRegistry meterRegistry;

//    @Value("${codesandbox.type:example}")
    private String type;


    @Override
    public QuestionSubmit doJudge(long questionSubmitId) {

        meterRegistry.counter("oj_demo_judge_total").increment();
        long start = System.nanoTime();
        String resultLabel = "unknown";
        QuestionSubmit questionSubmitResult = null;

        try {
            // 1）传入题目的提交 id，获取到对应的题目、提交信息（包含代码、编程语言等）
            QuestionSubmit questionSubmit = questionDubboService.getQuestionSubmitById(questionSubmitId);
            if (questionSubmit == null) {
                throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "提交信息不存在");
            }
            Long questionId = questionSubmit.getQuestionId();
            Question question = questionDubboService.getQuestionById(questionId);
            if (question == null) {
                throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "题目不存在");
            }
            // 2）如果题目提交状态不为等待中，就不用重复执行了
            if (!questionSubmit.getStatus().equals(QuestionSubmitStatusEnum.WAITING.getValue())) {
                throw new BusinessException(ErrorCode.OPERATION_ERROR, "题目正在判题中");
            }
            // 3）更改判题（题目提交）的状态为 “判题中”，防止重复执行
            QuestionSubmit questionSubmitUpdate = new QuestionSubmit();
            questionSubmitUpdate.setId(questionSubmitId);
            questionSubmitUpdate.setStatus(QuestionSubmitStatusEnum.RUNNING.getValue());
            boolean update = questionDubboService.getQuestionSubmitupdateById(questionSubmitUpdate);
            if (!update) {
                throw new BusinessException(ErrorCode.SYSTEM_ERROR, "题目状态更新错误");
            }
            // 4）调用沙箱，获取到执行结果
            CodeSandbox codeSandbox = CodeSandboxFactory.newInstance("remote");
            codeSandbox = new CodeSandboxProxy(codeSandbox);
            String language = questionSubmit.getLanguage();
            String code = questionSubmit.getCode();
            // 获取输入用例
            String judgeCaseStr = question.getJudgeCase();
            List<JudgeCase> judgeCaseList = JSONUtil.toList(judgeCaseStr, JudgeCase.class);
            List<String> inputList = judgeCaseList.stream().map(JudgeCase::getInput).collect(Collectors.toList());
            //构造判题请求
            ExecuteCodeRequest executeCodeRequest = ExecuteCodeRequest.builder()
                    .code(code)
                    .language(language)
                    .inputList(inputList)
                    .build();
            ExecuteCodeResponse executeCodeResponse = codeSandbox.executeCode(executeCodeRequest);
            List<String> outputList = executeCodeResponse.getOutputList();
            // 5）根据沙箱的执行结果，设置题目的判题状态和信息
            JudgeContext judgeContext = new JudgeContext();
            judgeContext.setJudgeInfo(executeCodeResponse.getJudgeInfo());
            judgeContext.setInputList(inputList);
            judgeContext.setOutputList(outputList);
            judgeContext.setJudgeCaseList(judgeCaseList);
            judgeContext.setQuestion(question);
            judgeContext.setQuestionSubmit(questionSubmit);
            //根据java判题需求进行判断
            JudgeInfo judgeInfo = judgeManager.doJudge(judgeContext);
            // 6）修改数据库中的判题结果
            questionSubmitUpdate = new QuestionSubmit();
            questionSubmitUpdate.setId(questionSubmitId);
            questionSubmitUpdate.setStatus(QuestionSubmitStatusEnum.SUCCEED.getValue());
            questionSubmitUpdate.setJudgeInfo(JSONUtil.toJsonStr(judgeInfo));
            update = questionDubboService.getQuestionSubmitupdateById(questionSubmitUpdate);
            if (!update) {
                throw new BusinessException(ErrorCode.SYSTEM_ERROR, "题目状态更新错误");
            }
            questionSubmitResult = questionDubboService.getQuestionSubmitById(questionId);
            // 监控
            if (judgeInfo != null || judgeInfo.getMessage() !=null) {
                resultLabel = judgeInfo.getMessage();
            } else {
                resultLabel = "null_message";
            }
            meterRegistry.counter("oj_demo_judge_result_total", "result", resultLabel).increment();
            long duration = System.nanoTime() - start;
            meterRegistry.timer("oj_demo_judge_duration", "result", resultLabel, "status", "success").record(duration, TimeUnit.NANOSECONDS);
        } catch (BusinessException e) {
            // 异常监控
            long duration = System.nanoTime() - start;
            meterRegistry.counter("oj_demo_judge_error_total").increment();
            meterRegistry.timer("oj_demo_judge_duration", "result", resultLabel, "status", "error").record(duration, TimeUnit.NANOSECONDS);
            throw e;
        }
        return questionSubmitResult;
    }
}
