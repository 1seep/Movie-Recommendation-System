package com.movie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movie.entity.Favorite;
import com.movie.mapper.FavoriteMapper;
import com.movie.service.FavoriteService;
import org.springframework.stereotype.Service;

@Service
public class FavoriteServiceImpl extends ServiceImpl<FavoriteMapper, Favorite> implements FavoriteService {

    @Override
    public boolean addFavorite(Integer userId, Integer movieId) {
        if (isFavorited(userId, movieId)) {
            return true;
        }
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setMovieId(movieId);
        return save(favorite);
    }

    @Override
    public boolean removeFavorite(Integer userId, Integer movieId) {
        QueryWrapper<Favorite> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId).eq("movie_id", movieId);
        return remove(wrapper);
    }

    @Override
    public boolean isFavorited(Integer userId, Integer movieId) {
        QueryWrapper<Favorite> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId).eq("movie_id", movieId);
        return count(wrapper) > 0;
    }
}
