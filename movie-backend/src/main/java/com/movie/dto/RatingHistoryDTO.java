package com.movie.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class RatingHistoryDTO {
    private Integer ratingId;
    private Integer movieId;
    private String movieTitle;
    private String movieType;
    private String posterUrl;
    private Integer score;
    private String comment;
    private LocalDateTime ratingTime;
}
