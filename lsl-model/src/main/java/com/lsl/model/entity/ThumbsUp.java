package com.lsl.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 点赞表
 * @TableName thumbs_up
 */
@TableName(value ="thumbs_up")
@Data
public class ThumbsUp implements Serializable {
    /**
     * 主键 ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户 ID
     */
    private Long userid;

    /**
     * 目标类型：solution-题解 discussion-讨论 comment-评论
     */
    private String targettype;

    /**
     * 目标 ID
     */
    private Long targetid;

    /**
     * 创建时间
     */
    private LocalDateTime createtime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}