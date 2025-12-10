package com.lsl.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 评论表
 * @TableName comment
 */
@TableName(value ="comment")
@Data
public class Comment implements Serializable {
    /**
     * 主键 ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 目标类型：solution-题解 discussion-讨论 comment-评论
     */
    private String targettype;

    /**
     * 目标 ID
     */
    private Long targetid;

    /**
     * 评论者用户 ID
     */
    private Long userid;

    /**
     * 评论内容
     */
    private String content;

    /**
     * 父评论 ID（用于回复评论）
     */
    private Long parentid;

    /**
     * 根评论 ID（用于查询整条评论链）
     */
    private Long rootid;

    /**
     * 回复给谁（用户 ID）
     */
    private Long replytouserid;

    /**
     * 点赞数
     */
    private Integer likecount;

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