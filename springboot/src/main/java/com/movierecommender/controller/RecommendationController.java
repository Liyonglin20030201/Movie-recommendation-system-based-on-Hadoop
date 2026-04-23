package com.movierecommender.controller;

import com.movierecommender.model.ApiResponse;
import com.movierecommender.model.Movie;
import com.movierecommender.model.Recommendation;
import com.movierecommender.service.RecommendationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/recommendations")
public class RecommendationController {

    private static final Logger logger = LoggerFactory.getLogger(RecommendationController.class);

    @Autowired
    private RecommendationService recommendationService;

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<Recommendation>>> getRecommendationsByUserId(
            @PathVariable Integer userId,
            @RequestParam(value = "limit", required = false, defaultValue = "10") Integer limit) {
        
        logger.info("Getting recommendations for user: {}, limit: {}", userId, limit);
        
        try {
            List<Recommendation> recommendations;
            if (limit != null && limit > 0) {
                recommendations = recommendationService.getRecommendationsByUserIdWithLimit(userId, limit);
            } else {
                recommendations = recommendationService.getRecommendationsByUserId(userId);
            }
            
            ApiResponse<List<Recommendation>> response = ApiResponse.success(recommendations);
            response.setCount(recommendations.size());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting recommendations for user {}: {}", userId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to get recommendations: " + e.getMessage()));
        }
    }

    @GetMapping("/top-rated")
    public ResponseEntity<ApiResponse<List<Movie>>> getTopRatedMovies(
            @RequestParam(value = "limit", required = false, defaultValue = "10") Integer limit) {
        
        logger.info("Getting top {} rated movies", limit);
        
        try {
            List<Movie> movies = recommendationService.getTopRatedMovies(limit);
            
            ApiResponse<List<Movie>> response = ApiResponse.success(movies);
            response.setCount(movies.size());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting top rated movies: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to get top rated movies: " + e.getMessage()));
        }
    }

    @GetMapping("/popular")
    public ResponseEntity<ApiResponse<List<Movie>>> getPopularMovies(
            @RequestParam(value = "limit", required = false, defaultValue = "10") Integer limit) {
        
        logger.info("Getting top {} popular movies", limit);
        
        try {
            List<Movie> movies = recommendationService.getPopularMovies(limit);
            
            ApiResponse<List<Movie>> response = ApiResponse.success(movies);
            response.setCount(movies.size());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting popular movies: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to get popular movies: " + e.getMessage()));
        }
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<Integer>>> getAllUserIds() {
        
        logger.info("Getting all user IDs");
        
        try {
            List<Integer> userIds = recommendationService.getAllUserIds();
            
            ApiResponse<List<Integer>> response = ApiResponse.success(userIds);
            response.setCount(userIds.size());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting user IDs: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to get user IDs: " + e.getMessage()));
        }
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStats() {
        
        logger.info("Getting system statistics");
        
        try {
            long recommendationCount = recommendationService.getRecommendationCount();
            List<Integer> userIds = recommendationService.getAllUserIds();
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("total_recommendations", recommendationCount);
            stats.put("total_users", userIds.size());
            stats.put("sample_users", userIds.size() > 10 ? userIds.subList(0, 10) : userIds);
            
            ApiResponse<Map<String, Object>> response = ApiResponse.success(stats);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error getting statistics: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to get statistics: " + e.getMessage()));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> health() {
        logger.debug("Health check request received");
        return ResponseEntity.ok(ApiResponse.success("Service is healthy", "Movie Recommendation API is running"));
    }
}
