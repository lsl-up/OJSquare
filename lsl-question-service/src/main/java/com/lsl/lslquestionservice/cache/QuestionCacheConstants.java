package com.lsl.lslquestionservice.cache;

/**
 * 题目缓存常量
 */
public class QuestionCacheConstants {
    
    /**
     * 缓存 Key 前缀
     */
    public static final String QUESTION_KEY_PREFIX = "oj:question:";
    
    /**
     * Hash Field 名称
     */
    public static final String FIELD_INFO = "info";                 // 静态信息
    public static final String FIELD_SUBMIT_NUM = "submitNum";     // 提交数
    public static final String FIELD_ACCEPTED_NUM = "acceptedNum"; // 通过数
    public static final String FIELD_THUMB_NUM = "thumbNum";       // 点赞数
    public static final String FIELD_FAVOUR_NUM = "favourNum";     // 收藏数
    
    /**
     * 空值标记（防止缓存穿透）
     */
    public static final String NULL_VALUE = "NULL";
    
    /**
     * 缓存过期时间（分钟）
     */
    public static final long CACHE_TTL_MINUTES = 30;
    public static final long NULL_CACHE_TTL_MINUTES = 5;
    
    /**
     * 生成缓存 Key
     */
    public static String getQuestionKey(Long id) {
        return QUESTION_KEY_PREFIX + id;
    }
}