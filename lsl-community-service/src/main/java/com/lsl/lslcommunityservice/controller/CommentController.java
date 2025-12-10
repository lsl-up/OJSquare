package com.lsl.lslcommunityservice.controller;

import com.lsl.lslcommunityservice.service.CommentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping
@Slf4j
public class CommentController {

    @Resource
    private CommentService commentService;
}
