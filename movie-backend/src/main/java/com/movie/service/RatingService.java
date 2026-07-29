package com.movie.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.movie.entity.Rating;

public interface RatingService extends IService<Rating> {
    Rating getUserRating(Integer userId, Integer movieId);
    boolean saveOrUpdateRating(Rating rating);
}