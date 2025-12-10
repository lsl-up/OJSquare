package com.lsl.model.dto.solution;


import java.io.Serializable;
import lombok.Data;


@Data
public class SolutionAddRequest implements Serializable {

    /**
     * 关联题目 ID
     */
    private Long questionid;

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
     * 状态：0-草稿 1-已发布 2-已隐藏
     */
    private Integer status;

}