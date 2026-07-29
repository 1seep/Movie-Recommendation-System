package com.movie.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.common.Result;
import com.movie.entity.Movie;
import com.movie.entity.User;
import com.movie.service.MovieService;
import com.movie.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/movie")
public class MovieController {

    @Autowired
    private MovieService movieService;

    @Autowired
    private UserService userService;

    @GetMapping("/list")
    public Result<IPage<Movie>> getMovies(@RequestParam(defaultValue = "1") Integer page,
                                         @RequestParam(defaultValue = "10") Integer size,
                                         @RequestParam(required = false) String keyword,
                                         @RequestParam(required = false) String type) {
        Page<Movie> pageParam = new Page<>(page, size);
        IPage<Movie> moviePage = movieService.getMoviesByPage(pageParam, keyword, type);
        return Result.success(moviePage);
    }

    @GetMapping("/{id}")
    public Result<Movie> getMovieById(@PathVariable Integer id) {
        Movie movie = movieService.getById(id);
        if (movie != null) {
            return Result.success(movie);
        }
        return Result.error("电影不存在");
    }

    @PostMapping
    public Result<String> addMovie(@RequestBody Movie movie, HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        User user = userService.getById(userId);
        if (!"admin".equals(user.getRole())) {
            return Result.error(403, "无权限操作");
        }
        if (movieService.save(movie)) {
            return Result.success("添加成功", null);
        }
        return Result.error("添加失败");
    }

    @PutMapping
    public Result<String> updateMovie(@RequestBody Movie movie, HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        User user = userService.getById(userId);
        if (!"admin".equals(user.getRole())) {
            return Result.error(403, "无权限操作");
        }
        if (movieService.updateById(movie)) {
            return Result.success("更新成功", null);
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<String> deleteMovie(@PathVariable Integer id, HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        User user = userService.getById(userId);
        if (!"admin".equals(user.getRole())) {
            return Result.error(403, "无权限操作");
        }
        if (movieService.removeById(id)) {
            return Result.success("删除成功", null);
        }
        return Result.error("删除失败");
    }

    @GetMapping("/{id}/rating")
    public Result<Double> getAverageRating(@PathVariable Integer id) {
        Double avgRating = movieService.getAverageRating(id);
        return Result.success(avgRating);
    }

    @GetMapping("/{id}/similar")
    public Result<IPage<Movie>> getSimilarMovies(
            @PathVariable Integer id,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "6") Integer size) {
        Movie movie = movieService.getById(id);
        if (movie == null) {
            return Result.error("电影不存在");
        }

        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Movie> wrapper =
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        wrapper.eq("type", movie.getType());
        wrapper.ne("id", id);
        wrapper.orderByDesc("id");
        Page<Movie> pageParam = new Page<>(page, size);
        IPage<Movie> resultPage = movieService.page(pageParam, wrapper);
        return Result.success(resultPage);
    }
}