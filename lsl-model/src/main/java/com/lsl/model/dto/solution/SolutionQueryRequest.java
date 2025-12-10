package com.lsl.model.dto.solution;

import com.lsl.lslcommon.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@EqualsAndHashCode(callSuper = true) //同时也需要比较父类的字段 如：页码
@Data
public class SolutionQueryRequest extends PageRequest implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * 关联题目 ID
     */
    private Long questionid;

    /**
     * 题解标题
     */
    private String title;

    /**
     * 编程语言
     */
    private String language;

    /**
     * 作者用户 ID
     */
    private Long userid;

    /**
     * 状态：0-草稿 1-已发布 2-已隐藏
     */
    private Integer status;

    private static final long serialVersionUID = 1L;
}
