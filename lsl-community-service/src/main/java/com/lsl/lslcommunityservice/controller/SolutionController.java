package com.lsl.lslcommunityservice.controller;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lsl.lslcommon.common.BaseResponse;
import com.lsl.lslcommon.common.ErrorCode;
import com.lsl.lslcommon.common.ResultUtils;
import com.lsl.lslcommon.exception.BusinessException;
import com.lsl.lslcommon.exception.ThrowUtils;
import com.lsl.lslcommunityservice.service.SolutionService;
import com.lsl.model.dto.solution.SolutionAddRequest;
import com.lsl.model.dto.solution.SolutionQueryRequest;
import com.lsl.model.entity.Solution;
import com.lsl.model.entity.User;
import com.lsl.model.vo.SolutionVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

import static com.lsl.lslcommon.constant.UserConstant.USER_LOGIN_STATE;

@RestController
@RequestMapping("/solution")
@Slf4j
public class SolutionController {

    @Resource
    private SolutionService solutionService;

    private User getLoginUser(HttpServletRequest request) {
        Object userObj = request.getSession().getAttribute(USER_LOGIN_STATE);
        User currentUser = (User) userObj;
        if (currentUser == null || currentUser.getId() == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        return currentUser;
    }

    /**
     * 发布题解
     */
    @PostMapping("/add")
    public BaseResponse<Long> addSolution(@RequestBody SolutionAddRequest request, HttpServletRequest httpRequest) {
        if (request == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Solution solution = new Solution();
        BeanUtils.copyProperties(request, solution);
        solutionService.validSolution(solution, true);
        User loginUser = getLoginUser(httpRequest);
        solution.setUserid(loginUser.getId());
        solution.setLikecount(0);
        solution.setCollectcount(0);
        solution.setViewcount(0);
        solution.setCommentcount(0);

        boolean save = solutionService.save(solution);
        ThrowUtils.throwIf(!save,ErrorCode.OPERATION_ERROR);


        return ResultUtils.success(solution.getId());
    }

    /**
     * 查看题解详情
     */
    @GetMapping("/{id}")
    public BaseResponse<SolutionVO> getSolutionById(@PathVariable Long id, HttpServletRequest request) {
        if (id <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Solution solution = solutionService.getById(id);
        if (solution == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR);
        }
        // 增加浏览量
        solutionService.incrementViewCount(id);
        // 获取封装类
        SolutionVO solutionVO = solutionService.getSolutionVo(solution, request);

        return ResultUtils.success(solutionVO);
    }

    /**
     * 题解列表（分页）
     */
    @PostMapping("/list")
    public BaseResponse<Page<SolutionVO>> listSolutionByPage(@RequestBody SolutionQueryRequest queryRequest, HttpServletRequest request) {
        long current = queryRequest.getCurrent();
        long size = queryRequest.getPageSize();

        Page<Solution> solutionPage = solutionService.page(
                new Page<>(current, size),
                solutionService.getQueryWrapper(queryRequest)
        );

        return ResultUtils.success(solutionService.getSolutionVOPage(solutionPage, request));
    }
}
