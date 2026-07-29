package com.movie.controller;

import com.movie.common.Result;
import com.movie.entity.Movie;
import com.movie.recommender.SimpleRecommender;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import javax.servlet.http.HttpSession;
import java.util.List;

@RestController
@RequestMapping("/api/recommend")
public class RecommendController {

    @Autowired
    private SimpleRecommender recommender;

    @GetMapping
    public Result<List<Movie>> getRecommendations(HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        
        List<Movie> recommendedMovies = recommender.recommendMovies(userId);
        return Result.success(recommendedMovies);
    }
}