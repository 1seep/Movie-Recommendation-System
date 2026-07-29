package com.movie.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.movie.entity.CommentLike;

public interface CommentLikeService extends IService<CommentLike> {

    long countByRatingId(Integer ratingId);

    boolean hasLiked(Integer userId, Integer ratingId);

    /**
     * @return true if liked after call, false if unliked
     */
    boolean toggleLike(Integer userId, Integer ratingId);
}
