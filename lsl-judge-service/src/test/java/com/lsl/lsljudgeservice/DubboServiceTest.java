package com.lsl.lsljudgeservice;

import com.lsl.lslserviceclient.api.JudgeDubboService;
import com.lsl.model.entity.QuestionSubmit;
import org.apache.dubbo.config.annotation.DubboReference;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class DubboServiceTest {

    @DubboReference(version = "1.0.0", check = false)
    private JudgeDubboService judgeDubboService;

    @Test
    public void testGetQuestionSubmit() {
        // 测试获取题目提交
        QuestionSubmit result = judgeDubboService.getQuestionSubmitById(1L);
        System.out.println("Result: " + result);
    }
}