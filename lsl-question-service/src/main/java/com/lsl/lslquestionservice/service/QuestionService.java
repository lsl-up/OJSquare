package com.lsl.lslquestionservice.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lsl.model.dto.question.QuestionQueryRequest;
import com.lsl.model.entity.Question;
import com.lsl.model.vo.QuestionVO;


import javax.servlet.http.HttpServletRequest;


public interface QuestionService extends IService<Question> {


    /**
     * 校验
     *
     * @param question
     * @param add
     */
    void validQuestion(Question question, boolean add);

    /**
     * 获取查询条件
     *
     * @param questionQueryRequest
     * @return
     */
    QueryWrapper<Question> getQueryWrapper(QuestionQueryRequest questionQueryRequest);
    
    /**
     * 获取题目封装
     *
     * @param question
     * @param request
     * @return
     */
    QuestionVO getQuestionVO(Question question, HttpServletRequest request);

    /**
     * 分页获取题目封装
     *
     * @param questionPage
     * @param request
     * @return
     */
    Page<QuestionVO> getQuestionVOPage(Page<Question> questionPage, HttpServletRequest request);


    /**
     * 根据id获取题目
     * @param id
     * @return
     */
    QuestionVO getQuestionVOById(long id, HttpServletRequest request);

    /**
     * 点赞
     * @param id
     * @return
     */
    boolean doThumb(long id, long questionId);

    /**
     * 取消点赞
     * @param questionId
     * @param userId
     * @return
     */
    boolean unThumb(long questionId, long userId);

    /**
     * 收藏
     * @param questionId
     * @param userId
     * @return
     */
    boolean doFavorite(long questionId, long userId);

    /**
     * 取消收藏
     * @param questionId
     * @param userId
     * @return
     */
    boolean unFavorite(long questionId, long userId);
}
