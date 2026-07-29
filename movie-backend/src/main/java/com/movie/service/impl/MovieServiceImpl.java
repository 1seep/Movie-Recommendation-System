package com.movie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movie.entity.Movie;
import com.movie.entity.Rating;
import com.movie.mapper.MovieMapper;
import com.movie.mapper.RatingMapper;
import com.movie.service.MovieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class MovieServiceImpl extends ServiceImpl<MovieMapper, Movie> implements MovieService {

    @Autowired
    private RatingMapper ratingMapper;

    @Override
    public IPage<Movie> getMoviesByPage(Page<Movie> page, String keyword, String type) {
        QueryWrapper<Movie> wrapper = new QueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.like("title", keyword.trim());
        }
        if (type != null && !type.trim().isEmpty()) {
            wrapper.eq("type", type.trim());
        }
        wrapper.orderByDesc("id");
        return baseMapper.selectPage(page, wrapper);
    }

    @Override
    public Double getAverageRating(Integer movieId) {
        QueryWrapper<Rating> wrapper = new QueryWrapper<>();
        wrapper.eq("movie_id", movieId);
        List<Rating> ratings = ratingMapper.selectList(wrapper);
        if (ratings.isEmpty()) {
            return 0.0;
        }
        double sum = 0;
        for (Rating rating : ratings) {
            sum += rating.getScore();
        }
        return sum / ratings.size();
    }
}