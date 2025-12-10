package com.lsl.model.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.lsl.model.entity.Solution;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class SolutionVO implements Serializable {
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
     * 创建时间
     */
    private LocalDateTime createtime;

    /**
     * 更新时间
     */
    private LocalDateTime updatetime;

    /**
     * 作者信息
     */
    private UserVO user;

    /**
     * 是否点赞
     */
    private Boolean isLiked;

    /**
     * 是否收藏
     */
    private Boolean isCollected;

    /**
     * 对象转包装类
     *
     * @param solution
     * @return
     */
    public static SolutionVO objToVo(Solution solution) {
        if (solution == null) {
            return null;
        }
        SolutionVO solutionVO = new SolutionVO();
        BeanUtils.copyProperties(solution, solutionVO);
        return solutionVO;
    }
}
