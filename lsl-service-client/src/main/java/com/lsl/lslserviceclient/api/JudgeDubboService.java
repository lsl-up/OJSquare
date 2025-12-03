package com.lsl.lslserviceclient.api;

import com.lsl.model.entity.QuestionSubmit;


public interface JudgeDubboService {

    /**
     * 执行判题
     *
     * @param questionSubmitId 题目提交ID
     * @return 判题后的提交记录
     */
    QuestionSubmit doJudge(long questionSubmitId);

    /**
     * 获取判题状态
     *
     * @param questionSubmitId 题目提交ID
     * @return 提交记录
     */
    QuestionSubmit getQuestionSubmitById(long questionSubmitId);
}
