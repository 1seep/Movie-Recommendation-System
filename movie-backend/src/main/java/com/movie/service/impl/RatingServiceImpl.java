package com.movie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movie.entity.Rating;
import com.movie.mapper.RatingMapper;
import com.movie.service.RatingService;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
public class RatingServiceImpl extends ServiceImpl<RatingMapper, Rating> implements RatingService {

    @Override
    public Rating getUserRating(Integer userId, Integer movieId) {
        QueryWrapper<Rating> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId).eq("movie_id", movieId);
        return baseMapper.selectOne(wrapper);
    }

    @Override
    public boolean saveOrUpdateRating(Rating rating) {
        Rating existingRating = getUserRating(rating.getUserId(), rating.getMovieId());
        if (existingRating != null) {
            existingRating.setScore(rating.getScore());
            existingRating.setComment(rating.getComment());
            existingRating.setRatingTime(LocalDateTime.now());
            return updateById(existingRating);
        } else {
            rating.setRatingTime(LocalDateTime.now());
            return save(rating);
        }
    }
}