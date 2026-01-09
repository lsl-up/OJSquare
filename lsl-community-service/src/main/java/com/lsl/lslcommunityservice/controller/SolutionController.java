package com.lsl.lslcommunityservice.controller;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lsl.lslcommon.common.BaseResponse;
import com.lsl.lslcommon.common.ErrorCode;
import com.lsl.lslcommon.common.ResultUtils;
import com.lsl.lslcommon.exception.BusinessException;
import com.lsl.lslcommon.exception.ThrowUtils;
import com.lsl.lslcommunityservice.config.CosConfig;
import com.lsl.lslcommunityservice.config.WebMvcConfig;
import com.lsl.lslcommunityservice.service.SolutionService;
import com.lsl.model.dto.solution.SolutionAddRequest;
import com.lsl.model.dto.solution.SolutionQueryRequest;
import com.lsl.model.entity.Solution;
import com.lsl.model.entity.User;
import com.lsl.model.vo.SolutionVO;
import com.qcloud.cos.COSClient;
import com.qcloud.cos.model.ObjectMetadata;
import com.qcloud.cos.model.PutObjectRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.UUID;

import static com.lsl.lslcommon.constant.UserConstant.USER_LOGIN_STATE;

@RestController
@RequestMapping("/solution")
@Slf4j
public class SolutionController {

    @Resource
    private SolutionService solutionService;

    @Resource
    private COSClient cosClient;

    @Resource
    private CosConfig cosConfig;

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

    /**
     * 上传题解中的图片（已改用腾讯云 COS 存储）
     */
    @PostMapping("/image/upload")
    public BaseResponse<String> uploadImage(@RequestParam("file") MultipartFile file,
                                            HttpServletRequest request) {
        // 登录校验
        getLoginUser(request);

        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "文件不能为空");
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "仅支持图片上传");
        }

        LocalDate today = LocalDate.now();
        String year = String.valueOf(today.getYear());
        String month = String.format("%02d", today.getMonthValue());
        String day = String.format("%02d", today.getDayOfMonth());

        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        } else {
            extension = ".png";
        }

        String filename = UUID.randomUUID().toString().replace("-", "") + extension;
        
        // ===================== COS 上传 =====================
        String key = "solution-images/" + year + "/" + month + "/" + day + "/" + filename;
        try {
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentLength(file.getSize());
            metadata.setContentType(file.getContentType());
            
            PutObjectRequest putRequest = new PutObjectRequest(
                cosConfig.getBucket(), key, file.getInputStream(), metadata);
            cosClient.putObject(putRequest);
            
            String url = cosConfig.getBaseUrl() + "/" + key;
            return ResultUtils.success(url);
        } catch (IOException e) {
            log.error("COS 上传图片失败", e);
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "上传图片失败");
        }
        
        /* ===================== 本地存储（已注释，本地调试用）=====================
        Path dirPath = Paths.get(WebMvcConfig.SOLUTION_UPLOAD_DIR, year, month, day);
        try {
            Files.createDirectories(dirPath);
        } catch (IOException e) {
            log.error("创建图片上传目录失败", e);
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "上传图片失败");
        }

        Path filePath = dirPath.resolve(filename);

        try {
            file.transferTo(filePath.toFile());
        } catch (IOException e) {
            log.error("保存上传图片失败", e);
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "上传图片失败");
        }

        String contextPath = request.getContextPath();
        String url = contextPath + "/solution-images/" + year + "/" + month + "/" + day + "/" + filename;
        return ResultUtils.success(url);
        */
    }
}
