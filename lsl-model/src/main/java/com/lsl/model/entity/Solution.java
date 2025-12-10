package com.lsl.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 题解表
 * @TableName solution
 */
@TableName(value ="solution")
@Data
public class Solution implements Serializable {
    /**
     * 主键 ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 关联题目 ID
     */
    private Long questionid;

    /**
     * 作者用户 ID
     */
    private Long userid;

    /**
     * 题解标题
     */
    private String title;

    /**
     * 题解内容（Markdown 格式）
     */
    private String content;

    /**
     * 编程语言（Java/Python/C++等）
     */
    private String language;

    /**
     * 代码示例
     */
    private String code;

    /**
     * 时间复杂度（如 O(n)）
     */
    private String timecomplexity;

    /**
     * 空间复杂度（如 O(1)）
     */
    private String spacecomplexity;

    /**
     * 浏览量
     */
    private Integer viewcount;

    /**
     * 点赞数
     */
    private Integer likecount;

    /**
     * 收藏数
     */
    private Integer collectcount;

    /**
     * 评论数
     */
    private Integer commentcount;

    /**
     * 状态：0-草稿 1-已发布 2-已隐藏
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createtime;

    /**
     * 更新时间
     */
    private LocalDateTime updatetime;

    /**
     * 是否删除：0-未删除 1-已删除
     */
    private Integer isdelete;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}