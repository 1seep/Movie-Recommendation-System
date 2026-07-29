package com.movie.recommender;

import com.movie.entity.Movie;
import com.movie.entity.Rating;
import com.movie.service.MovieService;
import com.movie.service.RatingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class SimpleRecommender {

    @Autowired
    private RatingService ratingService;

    @Autowired
    private MovieService movieService;

    public List<Movie> recommendMovies(Integer userId) {
        List<Rating> allRatings = ratingService.list();
        
        if (allRatings.isEmpty()) {
            return getPopularMovies();
        }

        Map<Integer, Map<Integer, Integer>> userMovieRatings = buildUserMovieMatrix(allRatings);
        
        List<Rating> userRatings = ratingService.list().stream()
                .filter(r -> r.getUserId().equals(userId))
                .collect(Collectors.toList());

        if (userRatings.size() < 3) {
            return getPopularMovies();
        }

        return collaborativeFiltering(userId, userMovieRatings, userRatings);
    }

    private Map<Integer, Map<Integer, Integer>> buildUserMovieMatrix(List<Rating> ratings) {
        Map<Integer, Map<Integer, Integer>> matrix = new HashMap<>();
        for (Rating rating : ratings) {
            matrix.computeIfAbsent(rating.getUserId(), k -> new HashMap<>())
                    .put(rating.getMovieId(), rating.getScore());
        }
        return matrix;
    }

    private List<Movie> getPopularMovies() {
        List<Movie> allMovies = movieService.list();
        return allMovies.stream()
                .sorted((m1, m2) -> {
                    Double avg1 = movieService.getAverageRating(m1.getId());
                    Double avg2 = movieService.getAverageRating(m2.getId());
                    return Double.compare(avg2, avg1);
                })
                .limit(10)
                .collect(Collectors.toList());
    }

    private List<Movie> collaborativeFiltering(Integer targetUserId, 
                                              Map<Integer, Map<Integer, Integer>> userMovieRatings,
                                              List<Rating> targetUserRatings) {
        Map<Integer, Double> similarities = new HashMap<>();
        Map<Integer, Integer> targetUserRatingsMap = targetUserRatings.stream()
                .collect(Collectors.toMap(Rating::getMovieId, Rating::getScore));

        for (Integer otherUserId : userMovieRatings.keySet()) {
            if (otherUserId.equals(targetUserId)) continue;
            
            double similarity = calculatePearsonCorrelation(
                    targetUserRatingsMap, userMovieRatings.get(otherUserId));
            similarities.put(otherUserId, similarity);
        }

        List<Integer> similarUserIds = similarities.entrySet().stream()
                .sorted(Map.Entry.<Integer, Double>comparingByValue().reversed())
                .limit(5)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        Map<Integer, Double> movieScores = new HashMap<>();
        for (Integer similarUserId : similarUserIds) {
            double similarity = similarities.get(similarUserId);
            Map<Integer, Integer> similarUserRatings = userMovieRatings.get(similarUserId);
            
            for (Map.Entry<Integer, Integer> entry : similarUserRatings.entrySet()) {
                Integer movieId = entry.getKey();
                if (!targetUserRatingsMap.containsKey(movieId)) {
                    double weightedScore = entry.getValue() * similarity;
                    movieScores.merge(movieId, weightedScore, Double::sum);
                }
            }
        }

        List<Integer> recommendedMovieIds = movieScores.entrySet().stream()
                .sorted(Map.Entry.<Integer, Double>comparingByValue().reversed())
                .limit(10)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        return movieService.listByIds(recommendedMovieIds);
    }

    private double calculatePearsonCorrelation(Map<Integer, Integer> ratings1, 
                                              Map<Integer, Integer> ratings2) {
        Set<Integer> commonMovies = new HashSet<>(ratings1.keySet());
        commonMovies.retainAll(ratings2.keySet());
        
        if (commonMovies.size() < 2) return 0.0;

        double sum1 = 0.0, sum2 = 0.0, sum1Sq = 0.0, sum2Sq = 0.0, pSum = 0.0;
        int n = commonMovies.size();

        for (Integer movieId : commonMovies) {
            int r1 = ratings1.get(movieId);
            int r2 = ratings2.get(movieId);
            sum1 += r1;
            sum2 += r2;
            sum1Sq += r1 * r1;
            sum2Sq += r2 * r2;
            pSum += r1 * r2;
        }

        double num = pSum - (sum1 * sum2 / n);
        double den = Math.sqrt((sum1Sq - sum1 * sum1 / n) * (sum2Sq - sum2 * sum2 / n));
        
        return den == 0 ? 0 : num / den;
    }
}