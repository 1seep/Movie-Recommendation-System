package com.movie.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.movie.entity.Favorite;

public interface FavoriteService extends IService<Favorite> {
    boolean addFavorite(Integer userId, Integer movieId);
    boolean removeFavorite(Integer userId, Integer movieId);
    boolean isFavorited(Integer userId, Integer movieId);
}
