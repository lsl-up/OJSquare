package com.lsl.lsljudgeservice.judge;


import com.lsl.lsljudgeservice.judge.strategy.DefaultJudgeStrategy;
import com.lsl.lsljudgeservice.judge.strategy.JavaLanguageJudgeStrategy;
import com.lsl.lsljudgeservice.judge.strategy.JudgeContext;
import com.lsl.lsljudgeservice.judge.strategy.JudgeStrategy;
import com.lsl.model.codesandbox.JudgeInfo;
import com.lsl.model.entity.QuestionSubmit;
import org.springframework.stereotype.Service;

/**
 * 判题管理（简化调用）
 */
@Service
public class JudgeManager {

    /**
     * 执行判题
     *
     * @param judgeContext
     * @return
     */
    JudgeInfo doJudge(JudgeContext judgeContext) {
        QuestionSubmit questionSubmit = judgeContext.getQuestionSubmit();
        String language = questionSubmit.getLanguage();
        JudgeStrategy judgeStrategy = new DefaultJudgeStrategy();
        if ("java".equals(language)) {
            judgeStrategy = new JavaLanguageJudgeStrategy();
        }
        return judgeStrategy.doJudge(judgeContext);
    }
}
