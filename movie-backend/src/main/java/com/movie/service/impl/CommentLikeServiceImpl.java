package com.movie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movie.entity.CommentLike;
import com.movie.mapper.CommentLikeMapper;
import com.movie.service.CommentLikeService;
import org.springframework.stereotype.Service;

@Service
public class CommentLikeServiceImpl extends ServiceImpl<CommentLikeMapper, CommentLike> implements CommentLikeService {

    @Override
    public long countByRatingId(Integer ratingId) {
        QueryWrapper<CommentLike> w = new QueryWrapper<>();
        w.eq("rating_id", ratingId);
        return count(w);
    }

    @Override
    public boolean hasLiked(Integer userId, Integer ratingId) {
        QueryWrapper<CommentLike> w = new QueryWrapper<>();
        w.eq("user_id", userId).eq("rating_id", ratingId);
        return count(w) > 0;
    }

    @Override
    public boolean toggleLike(Integer userId, Integer ratingId) {
        QueryWrapper<CommentLike> w = new QueryWrapper<>();
        w.eq("user_id", userId).eq("rating_id", ratingId);
        CommentLike existing = getOne(w, false);
        if (existing != null) {
            removeById(existing.getId());
            return false;
        }
        CommentLike like = new CommentLike();
        like.setUserId(userId);
        like.setRatingId(ratingId);
        save(like);
        return true;
    }
}
