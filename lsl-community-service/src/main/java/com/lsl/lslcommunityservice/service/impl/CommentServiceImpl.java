package com.lsl.lslcommunityservice.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lsl.lslcommunityservice.mapper.CommentMapper;
import com.lsl.model.entity.Comment;
import com.lsl.lslcommunityservice.service.CommentService;
import org.springframework.stereotype.Service;

/**
* @author 17400
* @description 针对表【comment(评论表)】的数据库操作Service实现
* @createDate 2025-12-06 10:40:08
*/
@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment>
    implements CommentService{

}




