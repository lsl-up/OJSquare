package com.lsl.lslquestionservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lsl.model.dto.question.QuestionStatsUpdateDTO;
import com.lsl.model.entity.Question;
import io.lettuce.core.dynamic.annotation.Param;

/**
*  针对表【question(题目)】的数据库操作Mapper
*/
public interface QuestionMapper extends BaseMapper<Question> {

    /**
     * 批量更新题目的统计字段（提交数 / 通过数 / 点赞数 / 收藏数）
     */
    int batchUpdateStats(@Param("list") java.util.List<QuestionStatsUpdateDTO> list);
}




