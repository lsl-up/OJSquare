package com.lsl.lslquestionservice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.lsl.lslcommon.common.ErrorCode;
import com.lsl.lslcommon.constant.CommonConstant;
import com.lsl.lslcommon.exception.BusinessException;
import com.lsl.lslcommon.exception.ThrowUtils;
import com.lsl.lslcommon.utils.SqlUtils;
import com.lsl.lslquestionservice.cache.QuestionCacheManager;
import com.lsl.lslquestionservice.mapper.QuestionMapper;
import com.lsl.lslquestionservice.service.QuestionService;

import com.lsl.lslserviceclient.api.UserDubboService;
import com.lsl.model.dto.question.QuestionQueryRequest;
import com.lsl.model.entity.Question;
import com.lsl.model.entity.User;
import com.lsl.model.vo.QuestionVO;
import com.lsl.model.vo.UserVO;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static com.lsl.lslcommon.common.ErrorCode.PARAMS_ERROR;
import static com.lsl.lslcommon.constant.UserConstant.USER_LOGIN_STATE;
import static com.lsl.lslquestionservice.cache.QuestionCacheConstants.*;


@Service
public class QuestionServiceImpl extends ServiceImpl<QuestionMapper, Question>
    implements QuestionService {

    @Resource
    private QuestionCacheManager questionCacheManager;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @DubboReference(version = "1.0.0", protocol = "tri", providedBy = "lsl-user-service-dubbo")
    private UserDubboService userDubboService;

    public static final String QUESTION_THUMB_PREFIX = "thumb:question:user:";
    public static final String QUESTION_FAVORITE_PREFIX = "favorite:question:user:";

    /**
     * 根据id获取题目
     * @param id
     * @param request
     * @return
     */
    @Override
    public QuestionVO getQuestionVOById(long id, HttpServletRequest request) {
        QuestionVO questionVO = null;
        boolean isHotkey = questionCacheManager.isHotkey(id);
        // 本地缓存
        if (isHotkey) {
            questionVO = (QuestionVO) questionCacheManager.getLocalCache(id);
            if (questionVO != null) {
                // 当前用户是否点赞收藏
                // 本地缓存污染防止点赞信息乱窜
                QuestionVO saveVO = new QuestionVO();
                BeanUtils.copyProperties(questionVO, saveVO);
                fillUserInteractionFlags(saveVO, request);
                return saveVO;
            }
        }
        // 查分布式缓存redis
        questionVO = questionCacheManager.getFromRedis(id);
        if (questionVO != null) {
            if (isHotkey) {
                questionCacheManager.setLocalCache(id, questionVO);
            }
            // 当前用户是否点赞收藏
            fillUserInteractionFlags(questionVO, request);
            return questionVO;
        }
        // 查数据库
        Question question = this.getById(id);
        // 缓存空对象
        if (question == null) {
            questionCacheManager.saveNullToRedis(id);
            return null;
        }
        questionVO = this.getQuestionVO(question, request);
        // 当前用户是否点赞收藏
        fillUserInteractionFlags(questionVO, request);
        // 缓存未命中添加缓存
        if (question != null) {
            questionCacheManager.saveToRedis(questionVO);
            if (isHotkey) {
                questionCacheManager.setLocalCache(id, questionVO);
            }
        }
        return questionVO;
    }

    /**
     * 是否点赞收藏
     * @param vo
     * @param request
     */
    public void fillUserInteractionFlags(QuestionVO vo, HttpServletRequest request) {
        // 未登录统一视为未点赞/未收藏
        Object userObj = request.getSession().getAttribute(USER_LOGIN_STATE);
        if (!(userObj instanceof User)) {
            vo.setIsThumbed(false);
            vo.setIsFavorited(false);
            return;
        }
        User user = (User) userObj;
        Long userId = user.getId();
        if (userId == null) {
            vo.setIsThumbed(false);
            vo.setIsFavorited(false);
            return;
        }
        // 已登录
        // Redis里查是否已点赞收藏
        Long questionId = vo.getId();
        String thumbKey = QUESTION_THUMB_PREFIX + userId;
        String favoriteKey = QUESTION_FAVORITE_PREFIX + userId;
        Boolean isThumb = redisTemplate.opsForSet().isMember(thumbKey, questionId);
        Boolean isFavorite = redisTemplate.opsForSet().isMember(favoriteKey, questionId);
        vo.setIsThumbed(Boolean.TRUE.equals(isThumb));
        vo.setIsFavorited(Boolean.TRUE.equals(isFavorite));
    }

    /**
     * 点赞
     * @param questionId
     * @param userId
     * @return
     */
    @Override
    public boolean doThumb(long questionId, long userId) {
        String key = getQuestionKey(questionId);
        Boolean hasKey = redisTemplate.hasKey(key);
        if (!hasKey) {
            return false;
        }
        String thumbKey = QUESTION_THUMB_PREFIX + userId;
        Long add = redisTemplate.opsForSet().add(thumbKey, questionId);
        if (add <= 0) {
            throw new BusinessException(PARAMS_ERROR, "已点赞");
        }
        Long hotField = incrementHotField(questionId, FIELD_THUMB_NUM, 1);
        if (hotField == null) {
            return false;
        }
        return true;
    }


    /**
     * 取消点赞
     * @param questionId
     * @param userId
     * @return
     */
    @Override
    public boolean unThumb(long questionId, long userId) {
        String key = getQuestionKey(questionId);
        Boolean hasKey = redisTemplate.hasKey(key);
        if (!hasKey) {
            return false;
        }
        String thumbKey = QUESTION_THUMB_PREFIX + userId;
        Long add = redisTemplate.opsForSet().remove(thumbKey, questionId);
        if (add <= 0) {
            throw new BusinessException(PARAMS_ERROR, "未点赞");
        }
        Long hotField = incrementHotField(questionId, FIELD_THUMB_NUM, -1);
        if (hotField == null) {
            return false;
        }
        return true;
    }

    /**
     * 收藏
     * @param questionId
     * @param userId
     * @return
     */
    public boolean doFavorite(long questionId, long userId) {
        String key = getQuestionKey(questionId);
        Boolean hasKey = redisTemplate.hasKey(key);
        if (!hasKey) {
            return false;
        }
        String favoriteKey = QUESTION_FAVORITE_PREFIX + userId;
        Long add = redisTemplate.opsForSet().add(favoriteKey, questionId);
        if (add <= 0) {
            throw new BusinessException(PARAMS_ERROR, "已收藏");
        }
        Long hotField = incrementHotField(questionId, FIELD_FAVOUR_NUM, 1);
        if (hotField == null) {
            return false;
        }
        return true;
    }

    /**
     * 收藏
     * @param questionId
     * @param userId
     * @return
     */
    public boolean unFavorite(long questionId, long userId) {
        // 判题题目是否存在
        String key = getQuestionKey(questionId);
        Boolean hasKey = redisTemplate.hasKey(key);
        if (!hasKey) {
            return false;
        }
        String favoriteKey = QUESTION_FAVORITE_PREFIX + userId;
        Long add = redisTemplate.opsForSet().remove(favoriteKey, questionId);
        if (add <= 0) {
            throw new BusinessException(PARAMS_ERROR, "未收藏");
        }
        Long hotField = incrementHotField(questionId, FIELD_FAVOUR_NUM, -1);
        if (hotField == null) {
            return false;
        }
        return true;
    }

    /**
     * 通用：对 Redis 中题目的某个“热字段”做原子增量，
     *      并尽可能更新本地缓存中的同字段。
     *
     * @param questionId 题目 ID
     * @param field      Redis Hash 中的字段名（如 FIELD_THUMB_NUM）
     * @param delta      增量（+1 / -1 等）
     * @return 新的字段值；如果 Redis 中不存在该题目/是空对象缓存，则返回 null
     */
    private Long incrementHotField(Long questionId, String field, int delta) {
        String redisKey = getQuestionKey(questionId);

        // 1. 只对“已在 Redis 中、且不是空对象”的题目做增量，避免创建“半截 Hash”
        Object infoVal = redisTemplate.opsForHash().get(redisKey, FIELD_INFO);
        if (infoVal == null || NULL_VALUE.equals(infoVal)) {
            return null;
        }

        // 2. 在 Redis 中原子增量（HINCRBY）
        Long newValue = redisTemplate
                .opsForHash()
                .increment(redisKey, field, delta);


        // 3. 如果本地缓存存在这一题目的 QuestionVO，则“就地”更新对应字段
        QuestionVO local = (QuestionVO) questionCacheManager.getLocalCache(questionId);
        if (local != null && newValue != null) {
            int v = newValue.intValue();
            switch (field) {
                case FIELD_THUMB_NUM:
                    local.setThumbNum(v);
                    break;
                case FIELD_FAVOUR_NUM:
                    local.setFavourNum(v);
                    break;
                case FIELD_SUBMIT_NUM:
                    local.setSubmitNum(v);
                    break;
                case FIELD_ACCEPTED_NUM:
                    local.setAcceptedNum(v);
                    break;
            }
        }
        return newValue;
    }

    /**
     * 校验题目是否合法
     * @param question
     * @param add
     */
    @Override
    public void validQuestion(Question question, boolean add) {
        if (question == null) {
            throw new BusinessException(PARAMS_ERROR);
        }
        String title = question.getTitle();
        String content = question.getContent();
        String tags = question.getTags();
        String answer = question.getAnswer();
        String judgeCase = question.getJudgeCase();
        String judgeConfig = question.getJudgeConfig();
        // 创建时，参数不能为空
        if (add) {
            ThrowUtils.throwIf(StringUtils.isAnyBlank(title, content, tags), PARAMS_ERROR);
        }
        // 有参数则校验
        if (StringUtils.isNotBlank(title) && title.length() > 80) {
            throw new BusinessException(PARAMS_ERROR, "标题过长");
        }
        if (StringUtils.isNotBlank(content) && content.length() > 8192) {
            throw new BusinessException(PARAMS_ERROR, "内容过长");
        }
        if (StringUtils.isNotBlank(answer) && answer.length() > 8192) {
            throw new BusinessException(PARAMS_ERROR, "答案过长");
        }
        if (StringUtils.isNotBlank(judgeCase) && judgeCase.length() > 8192) {
            throw new BusinessException(PARAMS_ERROR, "判题用例过长");
        }
        if (StringUtils.isNotBlank(judgeConfig) && judgeConfig.length() > 8192) {
            throw new BusinessException(PARAMS_ERROR, "判题配置过长");
        }
    }

    /**
     * 获取查询包装类（用户根据哪些字段查询，根据前端传来的请求对象，得到 mybatis 框架支持的查询 QueryWrapper 类）
     *
     * @param questionQueryRequest
     * @return
     */
    @Override
    public QueryWrapper<Question> getQueryWrapper(QuestionQueryRequest questionQueryRequest) {
        QueryWrapper<Question> queryWrapper = new QueryWrapper<>();
        if (questionQueryRequest == null) {
            return queryWrapper;
        }
        Long id = questionQueryRequest.getId();
        String title = questionQueryRequest.getTitle();
        String content = questionQueryRequest.getContent();
        List<String> tags = questionQueryRequest.getTags();
        String answer = questionQueryRequest.getAnswer();
        Long userId = questionQueryRequest.getUserId();
        String sortField = questionQueryRequest.getSortField();
        String sortOrder = questionQueryRequest.getSortOrder();

        // 拼接查询条件
        queryWrapper.like(StringUtils.isNotBlank(title), "title", title);
        queryWrapper.like(StringUtils.isNotBlank(content), "content", content);
        queryWrapper.like(StringUtils.isNotBlank(answer), "answer", answer);
        if (CollectionUtils.isNotEmpty(tags)) {
            for (String tag : tags) {
                queryWrapper.like("tags", "\"" + tag + "\"");
            }
        }
        queryWrapper.eq(ObjectUtils.isNotEmpty(id), "id", id);
        queryWrapper.eq(ObjectUtils.isNotEmpty(userId), "userId", userId);
        queryWrapper.eq("isDelete", false);
        queryWrapper.orderBy(SqlUtils.validSortField(sortField), sortOrder.equals(CommonConstant.SORT_ORDER_ASC),
                sortField);
        return queryWrapper;
    }

    @Override
    public QuestionVO getQuestionVO(Question question, HttpServletRequest request) {
        QuestionVO questionVO = QuestionVO.objToVo(question);
        // 1. 关联查询用户信息
        Long userId = question.getUserId();
        User user = null;
        if (userId != null && userId > 0) {
            user = userDubboService.getById(userId);
        }
        UserVO userVO = userDubboService.getUserVO(user);
        questionVO.setUserVO(userVO);
        return questionVO;
    }

    @Override
    public Page<QuestionVO> getQuestionVOPage(Page<Question> questionPage, HttpServletRequest request) {
        List<Question> questionList = questionPage.getRecords();
        Page<QuestionVO> questionVOPage = new Page<>(questionPage.getCurrent(), questionPage.getSize(), questionPage.getTotal());
        if (CollectionUtils.isEmpty(questionList)) {
            return questionVOPage;
        }
        // 1. 关联查询用户信息
        Set<Long> userIdSet = questionList.stream().map(Question::getUserId).collect(Collectors.toSet());
        Map<Long, List<User>> userIdUserListMap = userDubboService.listByIds(userIdSet).stream()
                .collect(Collectors.groupingBy(User::getId));
        
        // 2. 批量从 Redis 获取最新统计数据（Pipeline 优化）
        List<Long> questionIds = questionList.stream().map(Question::getId).collect(Collectors.toList());
        Map<Long, Map<String, Integer>> statsMap = questionCacheManager.batchGetStats(questionIds);
        
        // 填充信息
        List<QuestionVO> questionVOList = questionList.stream().map(question -> {
            QuestionVO questionVO = QuestionVO.objToVo(question);
            Long userId = question.getUserId();
            User user = null;
            if (userIdUserListMap.containsKey(userId)) {
                user = userIdUserListMap.get(userId).get(0);
            }
            questionVO.setUserVO(userDubboService.getUserVO(user));
            
            // 3. 用 Redis 中的实时统计数据覆盖 MySQL 的旧数据
            Map<String, Integer> stats = statsMap.get(question.getId());
            if (stats != null) {
                questionVO.setThumbNum(stats.getOrDefault(FIELD_THUMB_NUM, questionVO.getThumbNum()));
                questionVO.setFavourNum(stats.getOrDefault(FIELD_FAVOUR_NUM, questionVO.getFavourNum()));
                questionVO.setSubmitNum(stats.getOrDefault(FIELD_SUBMIT_NUM, questionVO.getSubmitNum()));
                questionVO.setAcceptedNum(stats.getOrDefault(FIELD_ACCEPTED_NUM, questionVO.getAcceptedNum()));
            }
            
            fillUserInteractionFlags(questionVO, request);
            return questionVO;
        }).collect(Collectors.toList());
        questionVOPage.setRecords(questionVOList);
        return questionVOPage;
    }


}




