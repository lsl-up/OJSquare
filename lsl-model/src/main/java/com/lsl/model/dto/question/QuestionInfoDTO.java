package com.lsl.model.dto.question;

import com.lsl.model.vo.QuestionVO;
import com.lsl.model.vo.UserVO;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 题目静态信息 DTO（用于缓存）
 * 不包含热数据（点赞、收藏、提交数等）
 */
@Data
public class QuestionInfoDTO implements Serializable {
    
    private Long id;
    private String title;
    private String content;
    private List<String> tags;
    private JudgeConfig judgeConfig;
    private Long userId;
    private Date createTime;
    private UserVO userVO;
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 从 QuestionVO 提取静态信息
     */
    public static QuestionInfoDTO fromVO(QuestionVO vo) {
        if (vo == null) return null;
        QuestionInfoDTO dto = new QuestionInfoDTO();
        dto.setId(vo.getId());
        dto.setTitle(vo.getTitle());
        dto.setContent(vo.getContent());
        dto.setTags(vo.getTags());
        dto.setJudgeConfig(vo.getJudgeConfig());
        dto.setUserId(vo.getUserId());
        dto.setCreateTime(vo.getCreateTime());
        dto.setUserVO(vo.getUserVO());
        return dto;
    }
    
    /**
     * 转换为 QuestionVO（需要外部填充热数据）
     */
    public QuestionVO toVO() {
        QuestionVO vo = new QuestionVO();
        vo.setId(this.id);
        vo.setTitle(this.title);
        vo.setContent(this.content);
        vo.setTags(this.tags);
        vo.setJudgeConfig(this.judgeConfig);
        vo.setUserId(this.userId);
        vo.setCreateTime(this.createTime);
        vo.setUserVO(this.userVO);
        return vo;
    }
}