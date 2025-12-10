package com.lsl.lslcommunityservice.service.impl;

import com.alibaba.cloud.commons.lang.StringUtils;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lsl.lslcommon.common.ErrorCode;
import com.lsl.lslcommon.exception.BusinessException;
import com.lsl.lslcommon.utils.SqlUtils;
import com.lsl.lslcommunityservice.mapper.SolutionMapper;
import com.lsl.lslserviceclient.api.UserDubboService;
import com.lsl.model.dto.solution.SolutionQueryRequest;
import com.lsl.model.entity.Solution;
import com.lsl.lslcommunityservice.service.SolutionService;
import com.lsl.model.entity.User;
import com.lsl.model.vo.SolutionVO;
import com.lsl.model.vo.UserVO;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;

import java.util.List;
import java.util.stream.Collectors;

import static com.lsl.lslcommon.constant.UserConstant.USER_LOGIN_STATE;

/**
* @author 17400
* @description 针对表【solution(题解表)】的数据库操作Service实现
* @createDate 2025-12-06 10:39:15
*/
@Service
public class SolutionServiceImpl extends ServiceImpl<SolutionMapper, Solution>
    implements SolutionService{

    @DubboReference(version = "1.0.0", protocol = "tri", providedBy = "lsl-user-service-dubbo")
    private UserDubboService userDubboService;

    @Override
    public void validSolution(Solution solution, boolean add) {
        String content = solution.getContent();
        String title = solution.getTitle();

        // 创建时参数不能为空
        if (add) {
            if (StringUtils.isBlank(title) || title.length() > 255) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "标题不符合要求");
            }
            if (StringUtils.isBlank(content)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "内容不能为空");
            }
            if (solution.getQuestionid() == null || solution.getQuestionid() <= 0) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "题目ID不合法");
            }
        }

        // 更新时，有参数则校验
        if (StringUtils.isNotBlank(title) && title.length() > 255) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "标题过长");
        }
    }

    @Override
    public void incrementViewCount(Long id) {
        this.update()
                .setSql("viewcount = viewcount + 1")
                .eq("id", id)
                .update();
    }

    @Override
    public SolutionVO getSolutionVo(Solution solution, HttpServletRequest request) {
        if (solution == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        SolutionVO solutionVO = new SolutionVO();
        BeanUtils.copyProperties(solution, solutionVO);

        UserVO userVO = new UserVO();
        Long userid = solution.getUserid();
        User author = userDubboService.getById(userid);
        if (author != null) {
            BeanUtils.copyProperties(author, userVO);
        }
        solutionVO.setUser(userVO);
        // 判断当前用户是否点赞/收藏（可选，后续实现）
        User loginUser = getLoginUser(request);
        if (loginUser != null) {
            // TODO: 查询当前用户是否点赞/收藏
            solutionVO.setIsLiked(false);
            solutionVO.setIsCollected(false);
        }
        return solutionVO;
    }

    @Override
    public Wrapper<Solution> getQueryWrapper(SolutionQueryRequest queryRequest) {
        QueryWrapper<Solution> queryWrapper = new QueryWrapper<>();
        if (queryRequest == null) {
            return null;
        }

        Long id = queryRequest.getId();
        Long questionid = queryRequest.getQuestionid();
        String title = queryRequest.getTitle();
        String language = queryRequest.getLanguage();
        Long userid = queryRequest.getUserid();
        Integer status = queryRequest.getStatus();
        String sortField = queryRequest.getSortField();
        String sortOrder = queryRequest.getSortOrder();

        queryWrapper.eq(id !=null,"id", id);
        queryWrapper.eq(questionid !=null,"questionid", questionid);
        queryWrapper.like(StringUtils.isNotBlank(title),"title", title);
        queryWrapper.eq(StringUtils.isNotBlank(language),"language", language);
        queryWrapper.eq(userid != null,"userid", userid);
        queryWrapper.eq(status != null, "status", status);

        // 默认只查询已发布的
        if (status == null) {
            queryWrapper.eq("status", 1);
        }

        // 排序
        queryWrapper.orderBy(SqlUtils.validSortField(sortField),sortOrder.equals("ascend"),sortField);
        return queryWrapper;
    }

    @Override
    public Page<SolutionVO> getSolutionVOPage(Page<Solution> solutionPage, HttpServletRequest request) {
        List<Solution> solutionList = solutionPage.getRecords();
        Page<SolutionVO> solutionVOPage = new Page<>(solutionPage.getCurrent(), solutionPage.getSize(), solutionPage.getTotal());
        if (solutionList.isEmpty()) {
            return solutionVOPage;
        }
        // 转换为 VO
        List<SolutionVO> solutionVOList = solutionList.stream()
                .map(solution -> getSolutionVo(solution, request))
                .collect(Collectors.toList());

        solutionVOPage.setRecords(solutionVOList);
        return solutionVOPage;
    }

    /**
     * 获取当前登录用户
     */
    private User getLoginUser(HttpServletRequest request) {
        Object userObj = request.getSession().getAttribute(USER_LOGIN_STATE);
        return (User) userObj;
    }
}




