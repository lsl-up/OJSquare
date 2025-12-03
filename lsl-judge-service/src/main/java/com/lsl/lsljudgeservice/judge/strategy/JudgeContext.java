package com.lsl.lsljudgeservice.judge.strategy;


import com.lsl.model.codesandbox.JudgeInfo;
import com.lsl.model.dto.question.JudgeCase;
import com.lsl.model.entity.Question;
import com.lsl.model.entity.QuestionSubmit;
import lombok.Data;

import java.util.List;

/**
 * 上下文（用于定义在策略中传递的参数）
 */
@Data
public class JudgeContext {

    private JudgeInfo judgeInfo;

    private List<String> inputList;

    private List<String> outputList;

    private List<JudgeCase> judgeCaseList;

    private Question question;

    private QuestionSubmit questionSubmit;

}
