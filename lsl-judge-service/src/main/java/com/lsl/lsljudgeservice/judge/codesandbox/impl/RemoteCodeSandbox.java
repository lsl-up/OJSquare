package com.lsl.lsljudgeservice.judge.codesandbox.impl;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.lsl.lslcommon.common.ErrorCode;
import com.lsl.lslcommon.exception.BusinessException;
import com.lsl.lsljudgeservice.judge.codesandbox.CodeSandbox;
import com.lsl.model.codesandbox.ExecuteCodeRequest;
import com.lsl.model.codesandbox.ExecuteCodeResponse;


/**
 * 远程代码沙箱（实际调用接口的沙箱）
 */
public class RemoteCodeSandbox implements CodeSandbox {
    @Override
    public ExecuteCodeResponse executeCode(ExecuteCodeRequest executeCodeRequest) {
        // String url = "localhost:8099/api/codesandbox/execute";  // 本地调试用
        String url = "http://lsl-codesanbox:8099/api/codesandbox/execute";  // Docker 容器名
        String requestStr = JSONUtil.toJsonStr(executeCodeRequest);
        String responseStr = HttpUtil.createPost(url)
                .body(requestStr)
                .execute()
                .body();
        if (responseStr.isBlank()) {
            throw new BusinessException(ErrorCode.API_REQUEST_ERROR,"远程沙箱调用异常：" + responseStr);
        }
        return JSONUtil.toBean(responseStr, ExecuteCodeResponse.class);
    }
}
