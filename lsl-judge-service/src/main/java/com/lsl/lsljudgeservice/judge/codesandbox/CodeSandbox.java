package com.lsl.lsljudgeservice.judge.codesandbox;


import com.lsl.model.codesandbox.ExecuteCodeRequest;
import com.lsl.model.codesandbox.ExecuteCodeResponse;

/**
 * 代码沙箱接口定义
 */
public interface CodeSandbox {

    /**
     * 执行代码
     *
     * @param executeCodeRequest
     * @return
     */
    ExecuteCodeResponse executeCode(ExecuteCodeRequest executeCodeRequest);
}
