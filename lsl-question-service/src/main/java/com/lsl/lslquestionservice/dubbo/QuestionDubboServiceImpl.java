package com.lsl.lslquestionservice.dubbo;

import com.lsl.lslquestionservice.service.QuestionService;
import com.lsl.lslquestionservice.service.QuestionSubmitService;
import com.lsl.lslserviceclient.api.QuestionDubboService;
import com.lsl.model.entity.Question;
import com.lsl.model.entity.QuestionSubmit;
import org.apache.dubbo.config.annotation.DubboService;

import javax.annotation.Resource;

@DubboService(
        version = "1.0.0",
        protocol = "tri",
        timeout = 10000
)
public class QuestionDubboServiceImpl implements QuestionDubboService {

    @Resource
    private QuestionService questionService;

    @Resource
    private QuestionSubmitService questionSubmitService;


    @Override
    public Question getQuestionById(long questionId) {
        return questionService.getById(questionId);
    }

    @Override
    public QuestionSubmit getQuestionSubmitById(long questionSubmitId) {
        return questionSubmitService.getById(questionSubmitId);
    }

    @Override
    public boolean getQuestionSubmitupdateById(QuestionSubmit questionSubmit) {
        return questionSubmitService.updateById(questionSubmit);
    }
}
