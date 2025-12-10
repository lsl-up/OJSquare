package com.lsl.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 讨论表
 * @TableName discussion
 */
@TableName(value ="discussion")
@Data
public class Discussion implements Serializable {
    /**
     * 主键 ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 关联题目 ID（可以是全站讨论，此时为NULL）
     */
    private Long questionid;

    /**
     * 发起人用户 ID
     */
    private Long userid;

    /**
     * 讨论标题
     */
    private String title;

    /**
     * 讨论内容
     */
    private String content;

    /**
     * 讨论类型：1-提问 2-分享 3-求助 4-其他
     */
    private Integer type;

    /**
     * 回复数
     */
    private Integer replycount;

    /**
     * 浏览量
     */
    private Integer viewcount;

    /**
     * 点赞数
     */
    private Integer likecount;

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