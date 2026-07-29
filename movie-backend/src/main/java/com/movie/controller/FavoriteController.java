package com.movie.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.common.Result;
import com.movie.entity.Favorite;
import com.movie.entity.Movie;
import com.movie.service.FavoriteService;
import com.movie.service.MovieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/favorite")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    @Autowired
    private MovieService movieService;

    @PostMapping("/{movieId}")
    public Result<String> addFavorite(@PathVariable Integer movieId, HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        if (favoriteService.addFavorite(userId, movieId)) {
            return Result.success("收藏成功", null);
        }
        return Result.error("收藏失败");
    }

    @DeleteMapping("/{movieId}")
    public Result<String> removeFavorite(@PathVariable Integer movieId, HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        if (favoriteService.removeFavorite(userId, movieId)) {
            return Result.success("取消收藏成功", null);
        }
        return Result.error("取消收藏失败");
    }

    @GetMapping("/check/{movieId}")
    public Result<Boolean> checkFavorite(@PathVariable Integer movieId, HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return Result.success(false);
        }
        boolean isFavorited = favoriteService.isFavorited(userId, movieId);
        return Result.success(isFavorited);
    }

    @GetMapping("/list")
    public Result<Page<Movie>> getFavorites(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }

        QueryWrapper<Favorite> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId).orderByDesc("create_time");
        Page<Favorite> favoritePage = new Page<>(page, size);
        Page<Favorite> resultPage = favoriteService.page(favoritePage, wrapper);

        List<Movie> movies = new ArrayList<>();
        for (Favorite favorite : resultPage.getRecords()) {
            Movie movie = movieService.getById(favorite.getMovieId());
            if (movie != null) {
                movies.add(movie);
            }
        }

        Page<Movie> moviePage = new Page<>(resultPage.getCurrent(), resultPage.getSize(), resultPage.getTotal());
        moviePage.setRecords(movies);
        return Result.success(moviePage);
    }
}
