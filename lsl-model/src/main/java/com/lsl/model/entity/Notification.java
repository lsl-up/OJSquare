package com.lsl.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 消息通知表
 * @TableName notification
 */
@TableName(value ="notification")
@Data
public class Notification implements Serializable {
    /**
     * 主键 ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 接收通知的用户 ID
     */
    private Long userid;

    /**
     * 触发通知的用户 ID
     */
    private Long fromuserid;

    /**
     * 通知类型：like-点赞 comment-评论 reply-回复 system-系统通知
     */
    private String type;

    /**
     * 目标类型
     */
    private String targettype;

    /**
     * 目标 ID
     */
    private Long targetid;

    /**
     * 通知内容
     */
    private String content;

    /**
     * 是否已读：0-未读 1-已读
     */
    private Integer isread;

    /**
     * 创建时间
     */
    private LocalDateTime createtime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}