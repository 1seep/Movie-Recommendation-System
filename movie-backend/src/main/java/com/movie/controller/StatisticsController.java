package com.movie.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.movie.common.Result;
import com.movie.entity.Movie;
import com.movie.entity.Rating;
import com.movie.entity.User;
import com.movie.service.MovieService;
import com.movie.service.RatingService;
import com.movie.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Autowired
    private MovieService movieService;

    @Autowired
    private RatingService ratingService;

    @Autowired
    private UserService userService;

    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverview() {
        Map<String, Object> overview = new HashMap<>();
        overview.put("totalMovies", movieService.count());
        overview.put("totalUsers", userService.count());
        overview.put("totalRatings", ratingService.count());

        List<Rating> allRatings = ratingService.list();
        double avgScore = allRatings.isEmpty() ? 0.0
                : allRatings.stream().mapToInt(Rating::getScore).average().orElse(0.0);
        overview.put("averageScore", Math.round(avgScore * 10.0) / 10.0);

        long commentCount = allRatings.stream()
                .filter(r -> r.getComment() != null && !r.getComment().trim().isEmpty())
                .count();
        overview.put("commentCount", commentCount);

        return Result.success(overview);
    }

    @GetMapping("/type-distribution")
    public Result<List<Map<String, Object>>> getTypeDistribution() {
        List<Movie> movies = movieService.list();
        Map<String, Long> typeCount = movies.stream()
                .collect(Collectors.groupingBy(Movie::getType, Collectors.counting()));

        List<Map<String, Object>> result = typeCount.entrySet().stream()
                .map(entry -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("name", entry.getKey());
                    item.put("value", entry.getValue());
                    return item;
                })
                .sorted((a, b) -> Long.compare((Long) b.get("value"), (Long) a.get("value")))
                .collect(Collectors.toList());

        return Result.success(result);
    }

    @GetMapping("/score-distribution")
    public Result<List<Map<String, Object>>> getScoreDistribution() {
        List<Rating> ratings = ratingService.list();
        Map<Integer, Long> scoreCount = ratings.stream()
                .collect(Collectors.groupingBy(Rating::getScore, Collectors.counting()));

        List<Map<String, Object>> result = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            Map<String, Object> item = new HashMap<>();
            item.put("score", i + "分");
            item.put("count", scoreCount.getOrDefault(i, 0L));
            result.add(item);
        }

        return Result.success(result);
    }

    @GetMapping("/top-movies")
    public Result<List<Map<String, Object>>> getTopMovies() {
        List<Movie> movies = movieService.list();
        List<Map<String, Object>> result = new ArrayList<>();

        for (Movie movie : movies) {
            Double avgRating = movieService.getAverageRating(movie.getId());
            if (avgRating > 0) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", movie.getId());
                item.put("name", movie.getTitle());
                item.put("score", Math.round(avgRating * 10.0) / 10.0);
                item.put("type", movie.getType());
                item.put("director", movie.getDirector());
                item.put("posterUrl", movie.getPosterUrl());
                result.add(item);
            }
        }

        result.sort((a, b) -> Double.compare((Double) b.get("score"), (Double) a.get("score")));
        if (result.size() > 10) {
            result = result.subList(0, 10);
        }

        return Result.success(result);
    }

    @GetMapping("/year-distribution")
    public Result<List<Map<String, Object>>> getYearDistribution() {
        List<Movie> movies = movieService.list();
        Map<Integer, Long> yearCount = movies.stream()
                .filter(m -> m.getYear() != null)
                .collect(Collectors.groupingBy(Movie::getYear, TreeMap::new, Collectors.counting()));

        List<Map<String, Object>> result = yearCount.entrySet().stream()
                .map(entry -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("year", String.valueOf(entry.getKey()));
                    item.put("count", entry.getValue());
                    return item;
                })
                .collect(Collectors.toList());

        return Result.success(result);
    }
}
