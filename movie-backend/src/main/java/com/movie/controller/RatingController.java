package com.movie.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.common.Result;
import com.movie.dto.MovieCommentDTO;
import com.movie.dto.RatingAdminDTO;
import com.movie.dto.RatingHistoryDTO;
import com.movie.entity.Movie;
import com.movie.entity.Rating;
import com.movie.entity.User;
import com.movie.service.CommentLikeService;
import com.movie.service.MovieService;
import com.movie.service.RatingService;
import com.movie.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rating")
public class RatingController {

    @Autowired
    private RatingService ratingService;

    @Autowired
    private MovieService movieService;

    @Autowired
    private UserService userService;

    @Autowired
    private CommentLikeService commentLikeService;

    @GetMapping("/movie/{movieId}/comments")
    public Result<List<MovieCommentDTO>> getMovieComments(@PathVariable Integer movieId, HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        QueryWrapper<Rating> wrapper = new QueryWrapper<>();
        wrapper.eq("movie_id", movieId).orderByDesc("rating_time");
        List<Rating> ratings = ratingService.list(wrapper);

        List<MovieCommentDTO> list = new ArrayList<>();
        for (Rating r : ratings) {
            if (r.getComment() == null || r.getComment().trim().isEmpty()) {
                continue;
            }
            User u = userService.getById(r.getUserId());
            MovieCommentDTO dto = new MovieCommentDTO();
            dto.setRatingId(r.getId());
            dto.setUserId(r.getUserId());
            if (u != null) {
                String nick = u.getNickname();
                dto.setDisplayName(nick != null && !nick.trim().isEmpty() ? nick : u.getUsername());
            } else {
                dto.setDisplayName("用户");
            }
            dto.setScore(r.getScore());
            dto.setComment(r.getComment());
            dto.setLikeCount(commentLikeService.countByRatingId(r.getId()));
            dto.setLikedByMe(userId != null && commentLikeService.hasLiked(userId, r.getId()));
            dto.setOwnComment(userId != null && userId.equals(r.getUserId()));
            dto.setRatingTime(r.getRatingTime());
            list.add(dto);
        }

        list.sort(Comparator
                .comparingLong((MovieCommentDTO d) -> d.getLikeCount() != null ? d.getLikeCount() : 0L)
                .reversed()
                .thenComparing(MovieCommentDTO::getRatingTime, Comparator.nullsLast(Comparator.reverseOrder())));

        return Result.success(list);
    }

    @PostMapping("/{ratingId}/like/toggle")
    public Result<Map<String, Object>> toggleCommentLike(@PathVariable Integer ratingId, HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        Rating rating = ratingService.getById(ratingId);
        if (rating == null) {
            return Result.error("评价不存在");
        }
        if (rating.getUserId().equals(userId)) {
            return Result.error("不能点赞自己的评论");
        }
        if (rating.getComment() == null || rating.getComment().trim().isEmpty()) {
            return Result.error("该条评价无评论内容");
        }

        boolean liked = commentLikeService.toggleLike(userId, ratingId);
        Map<String, Object> body = new HashMap<>();
        body.put("liked", liked);
        body.put("likeCount", commentLikeService.countByRatingId(ratingId));
        return Result.success(body);
    }

    @PostMapping
    public Result<String> rateMovie(@RequestBody Rating rating, HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        
        if (rating.getScore() < 1 || rating.getScore() > 5) {
            return Result.error("评分必须在1-5之间");
        }
        
        rating.setUserId(userId);
        if (ratingService.saveOrUpdateRating(rating)) {
            return Result.success("评分成功", null);
        }
        return Result.error("评分失败");
    }

    @GetMapping("/user/{movieId}")
    public Result<Rating> getUserRating(@PathVariable Integer movieId, HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        
        Rating rating = ratingService.getUserRating(userId, movieId);
        return Result.success(rating);
    }

    @GetMapping("/history")
    public Result<List<RatingHistoryDTO>> getRatingHistory(HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        
        QueryWrapper<Rating> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId).orderByDesc("rating_time");
        List<Rating> ratings = ratingService.list(wrapper);
        
        List<RatingHistoryDTO> historyList = new ArrayList<>();
        for (Rating rating : ratings) {
            Movie movie = movieService.getById(rating.getMovieId());
            if (movie != null) {
                RatingHistoryDTO dto = new RatingHistoryDTO();
                dto.setRatingId(rating.getId());
                dto.setMovieId(movie.getId());
                dto.setMovieTitle(movie.getTitle());
                dto.setMovieType(movie.getType());
                dto.setPosterUrl(movie.getPosterUrl());
                dto.setScore(rating.getScore());
                dto.setComment(rating.getComment());
                dto.setRatingTime(rating.getRatingTime());
                historyList.add(dto);
            }
        }
        
        return Result.success(historyList);
    }

    @PutMapping("/{id}")
    public Result<String> updateRating(@PathVariable Integer id, @RequestBody Rating rating, HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        
        Rating existingRating = ratingService.getById(id);
        if (existingRating == null) {
            return Result.error("评价记录不存在");
        }
        
        if (!existingRating.getUserId().equals(userId)) {
            return Result.error(403, "无权限修改");
        }
        
        if (rating.getScore() < 1 || rating.getScore() > 5) {
            return Result.error("评分必须在1-5之间");
        }
        
        existingRating.setScore(rating.getScore());
        existingRating.setComment(rating.getComment());
        if (ratingService.updateById(existingRating)) {
            return Result.success("修改成功", null);
        }
        return Result.error("修改失败");
    }

    @DeleteMapping("/{id}")
    public Result<String> deleteRating(@PathVariable Integer id, HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        
        Rating existingRating = ratingService.getById(id);
        if (existingRating == null) {
            return Result.error("评价记录不存在");
        }
        
        if (!existingRating.getUserId().equals(userId)) {
            return Result.error(403, "无权限删除");
        }
        
        if (ratingService.removeById(id)) {
            return Result.success("删除成功", null);
        }
        return Result.error("删除失败");
    }

    @GetMapping("/all")
    public Result<IPage<RatingAdminDTO>> getAllRatings(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        
        User user = userService.getById(userId);
        if (!"admin".equals(user.getRole())) {
            return Result.error(403, "无权限操作");
        }
        
        Page<Rating> pageParam = new Page<>(page, size);
        QueryWrapper<Rating> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("rating_time");
        IPage<Rating> ratingPage = ratingService.page(pageParam, wrapper);
        
        List<RatingAdminDTO> dtoList = new ArrayList<>();
        for (Rating rating : ratingPage.getRecords()) {
            RatingAdminDTO dto = new RatingAdminDTO();
            dto.setRatingId(rating.getId());
            dto.setUserId(rating.getUserId());
            dto.setMovieId(rating.getMovieId());
            dto.setScore(rating.getScore());
            dto.setComment(rating.getComment());
            dto.setRatingTime(rating.getRatingTime());
            
            User rater = userService.getById(rating.getUserId());
            if (rater != null) {
                dto.setUsername(rater.getUsername());
                dto.setNickname(rater.getNickname());
            }
            
            Movie movie = movieService.getById(rating.getMovieId());
            if (movie != null) {
                dto.setMovieTitle(movie.getTitle());
                dto.setMovieType(movie.getType());
                dto.setPosterUrl(movie.getPosterUrl());
            }
            
            dtoList.add(dto);
        }
        
        IPage<RatingAdminDTO> resultPage = new Page<>(ratingPage.getCurrent(), ratingPage.getSize(), ratingPage.getTotal());
        resultPage.setRecords(dtoList);
        
        return Result.success(resultPage);
    }

    @DeleteMapping("/admin/{id}")
    public Result<String> adminDeleteRating(@PathVariable Integer id, HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        
        User user = userService.getById(userId);
        if (!"admin".equals(user.getRole())) {
            return Result.error(403, "无权限操作");
        }
        
        if (ratingService.removeById(id)) {
            return Result.success("删除成功", null);
        }
        return Result.error("删除失败");
    }
}