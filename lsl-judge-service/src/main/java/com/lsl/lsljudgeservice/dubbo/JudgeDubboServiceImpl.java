package com.lsl.lsljudgeservice.dubbo;

import com.lsl.lsljudgeservice.judge.JudgeService;
import com.lsl.lslserviceclient.api.JudgeDubboService;
import com.lsl.lslserviceclient.api.QuestionDubboService;
import com.lsl.model.entity.QuestionSubmit;
import org.apache.dubbo.config.annotation.DubboReference;
import org.apache.dubbo.config.annotation.DubboService;

import javax.annotation.Resource;

@DubboService(
        version = "1.0.0",
        protocol = "tri",
        timeout = 30000
)
public class JudgeDubboServiceImpl implements JudgeDubboService {

    @Resource
    private JudgeService judgeService;

    @DubboReference(
            version = "1.0.0",
            protocol = "tri",
            timeout = 10000,
            check = false,    // 启动时不检查服务是否可用
            providedBy = "lsl-question-service-dubbo"
    )
    private QuestionDubboService questionDubboService;

    @Override
    public QuestionSubmit doJudge(long questionSubmitId) {
        // 调用原有的判题逻辑
        return judgeService.doJudge(questionSubmitId);
    }

    @Override
    public QuestionSubmit getQuestionSubmitById(long questionSubmitId) {
        // 通过 Dubbo 调用 Question Service
        return questionDubboService.getQuestionSubmitById(questionSubmitId);
    }
}
