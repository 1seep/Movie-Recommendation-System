package com.movie.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class RatingAdminDTO {
    private Integer ratingId;
    private Integer userId;
    private String username;
    private String nickname;
    private Integer movieId;
    private String movieTitle;
    private String movieType;
    private String posterUrl;
    private Integer score;
    private String comment;
    private LocalDateTime ratingTime;
}
