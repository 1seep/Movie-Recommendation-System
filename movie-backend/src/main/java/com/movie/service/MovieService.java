package com.movie.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.movie.entity.Movie;

public interface MovieService extends IService<Movie> {
    IPage<Movie> getMoviesByPage(Page<Movie> page, String keyword, String type);
    Double getAverageRating(Integer movieId);
}