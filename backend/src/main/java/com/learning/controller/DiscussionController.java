package com.learning.controller;

import com.learning.common.PageResult;
import com.learning.common.Result;
import com.learning.entity.Comment;
import com.learning.entity.Discussion;
import com.learning.security.SecurityUtils;
import com.learning.service.CommentService;
import com.learning.service.DiscussionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Api(tags = "讨论社区")
@RestController
@RequestMapping("/discussion")
@RequiredArgsConstructor
public class DiscussionController {

    private final DiscussionService discussionService;
    private final CommentService commentService;

    @ApiOperation("分页查询讨论列表")
    @GetMapping("/list")
    public Result<PageResult<Discussion>> list(Discussion discussion,
                                               @RequestParam(defaultValue = "1") Integer pageNum,
                                               @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(discussionService.selectDiscussionPage(discussion, pageNum, pageSize));
    }

    @ApiOperation("获取讨论详情")
    @GetMapping("/detail/{id}")
    public Result<Map<String, Object>> getDetail(@PathVariable Long id) {
        discussionService.incrementViewCount(id);
        Discussion discussion = discussionService.selectDiscussionById(id);
        List<Comment> comments = commentService.selectCommentTree(id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("discussion", discussion);
        result.put("comments", comments);
        return Result.success(result);
    }

    @ApiOperation("发布讨论")
    @PostMapping
    public Result<Void> add(@RequestBody Discussion discussion) {
        discussion.setUserId(SecurityUtils.getUserId());
        discussionService.insertDiscussion(discussion);
        return Result.success();
    }

    @ApiOperation("修改讨论")
    @PutMapping
    public Result<Void> edit(@RequestBody Discussion discussion) {
        discussionService.updateDiscussion(discussion);
        return Result.success();
    }

    @ApiOperation("删除讨论")
    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        discussionService.deleteDiscussion(id);
        return Result.success();
    }

    @ApiOperation("设置置顶")
    @PutMapping("/top/{id}/{isTop}")
    public Result<Void> setTop(@PathVariable Long id, @PathVariable Integer isTop) {
        discussionService.setTop(id, isTop);
        return Result.success();
    }

    @ApiOperation("设置精华")
    @PutMapping("/essence/{id}/{isEssence}")
    public Result<Void> setEssence(@PathVariable Long id, @PathVariable Integer isEssence) {
        discussionService.setEssence(id, isEssence);
        return Result.success();
    }

    @ApiOperation("发表评论")
    @PostMapping("/comment")
    public Result<Void> addComment(@RequestBody Comment comment) {
        comment.setUserId(SecurityUtils.getUserId());
        commentService.insertComment(comment);
        return Result.success();
    }

    @ApiOperation("删除评论")
    @DeleteMapping("/comment/{id}")
    public Result<Void> removeComment(@PathVariable Long id) {
        commentService.deleteComment(id);
        return Result.success();
    }

    @ApiOperation("点赞评论")
    @PostMapping("/comment/like/{id}")
    public Result<Void> likeComment(@PathVariable Long id) {
        commentService.likeComment(id);
        return Result.success();
    }
}




