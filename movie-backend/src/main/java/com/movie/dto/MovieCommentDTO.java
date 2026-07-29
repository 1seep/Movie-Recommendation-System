package com.movie.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MovieCommentDTO {
    private Integer ratingId;
    private Integer userId;
    private String displayName;
    private Integer score;
    private String comment;
    private Long likeCount;
    private Boolean likedByMe;
    private Boolean ownComment;
    private LocalDateTime ratingTime;
}
