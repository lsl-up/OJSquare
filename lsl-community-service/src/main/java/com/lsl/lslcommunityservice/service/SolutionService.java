package com.lsl.lslcommunityservice.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lsl.model.dto.solution.SolutionQueryRequest;
import com.lsl.model.entity.Solution;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lsl.model.vo.SolutionVO;

import javax.servlet.http.HttpServletRequest;

/**
* @author 17400
* @description 针对表【solution(题解表)】的数据库操作Service
* @createDate 2025-12-06 10:39:15
*/
public interface SolutionService extends IService<Solution> {

    /**
     * 校验题解参数
     */
    void validSolution(Solution solution, boolean add);

    /**
     * 增加浏览量
     */
    void incrementViewCount(Long id);

    /**
     * 获取题解封装
     *
     * @return
     */
    SolutionVO getSolutionVo(Solution solution, HttpServletRequest request);

    /**
     * 获取查询条件
     */
    Wrapper<Solution> getQueryWrapper(SolutionQueryRequest queryRequest);

    /**
     * 分页获取题解封装
     */
    Page<SolutionVO> getSolutionVOPage(Page<Solution> solutionPage, HttpServletRequest request);
}
