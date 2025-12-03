package com.lsl.lslserviceclient.api;

import com.lsl.model.entity.Question;
import com.lsl.model.entity.QuestionSubmit;

public interface QuestionDubboService {

    /**
     * 根据ID获取题目
     */
    Question getQuestionById(long questionId);

    /**
     * 根据ID获取题目提交
     */
    QuestionSubmit getQuestionSubmitById(long questionSubmitId);

    /**
     * 更新题目提交状态
     */
    boolean getQuestionSubmitupdateById(QuestionSubmit questionSubmit);
}
