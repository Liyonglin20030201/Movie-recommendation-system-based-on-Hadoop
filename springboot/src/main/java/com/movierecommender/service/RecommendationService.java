package com.movierecommender.service;

import com.movierecommender.model.Movie;
import com.movierecommender.model.Recommendation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Service
public class RecommendationService {

    private static final Logger logger = LoggerFactory.getLogger(RecommendationService.class);

    @Autowired
    private JdbcTemplate hiveJdbcTemplate;

    public List<Recommendation> getRecommendationsByUserId(Integer userId) {
        logger.debug("Getting recommendations for user: {}", userId);
        
        String sql = "SELECT userId, movieId, score FROM user_recommendations WHERE userId = ? ORDER BY score DESC";
        
        try {
            List<Recommendation> recommendations = hiveJdbcTemplate.query(
                    sql,
                    new Object[]{userId},
                    new RecommendationRowMapper()
            );
            
            for (int i = 0; i < recommendations.size(); i++) {
                recommendations.get(i).setRank(i + 1);
            }
            
            logger.debug("Found {} recommendations for user {}", recommendations.size(), userId);
            return recommendations;
            
        } catch (Exception e) {
            logger.error("Error getting recommendations for user {}: {}", userId, e.getMessage(), e);
            throw new RuntimeException("Failed to get recommendations: " + e.getMessage(), e);
        }
    }

    public List<Recommendation> getRecommendationsByUserIdWithLimit(Integer userId, Integer limit) {
        logger.debug("Getting top {} recommendations for user: {}", limit, userId);
        
        String sql = "SELECT userId, movieId, score FROM user_recommendations WHERE userId = ? ORDER BY score DESC LIMIT ?";
        
        try {
            List<Recommendation> recommendations = hiveJdbcTemplate.query(
                    sql,
                    new Object[]{userId, limit},
                    new RecommendationRowMapper()
            );
            
            for (int i = 0; i < recommendations.size(); i++) {
                recommendations.get(i).setRank(i + 1);
            }
            
            logger.debug("Found {} recommendations for user {}", recommendations.size(), userId);
            return recommendations;
            
        } catch (Exception e) {
            logger.error("Error getting recommendations for user {}: {}", userId, e.getMessage(), e);
            throw new RuntimeException("Failed to get recommendations: " + e.getMessage(), e);
        }
    }

    public List<Movie> getTopRatedMovies(Integer limit) {
        logger.debug("Getting top {} rated movies", limit);
        
        String sql = "SELECT movieId, avg_rating, rating_count FROM top_rated_movies LIMIT ?";
        
        try {
            List<Movie> movies = hiveJdbcTemplate.query(
                    sql,
                    new Object[]{limit},
                    new MovieRowMapper()
            );
            
            logger.debug("Found {} top rated movies", movies.size());
            return movies;
            
        } catch (Exception e) {
            logger.error("Error getting top rated movies: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to get top rated movies: " + e.getMessage(), e);
        }
    }

    public List<Movie> getPopularMovies(Integer limit) {
        logger.debug("Getting top {} popular movies", limit);
        
        String sql = "SELECT movieId, rating_count, avg_rating FROM popular_movies LIMIT ?";
        
        try {
            List<Movie> movies = hiveJdbcTemplate.query(
                    sql,
                    new Object[]{limit},
                    new MovieRowMapper()
            );
            
            logger.debug("Found {} popular movies", movies.size());
            return movies;
            
        } catch (Exception e) {
            logger.error("Error getting popular movies: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to get popular movies: " + e.getMessage(), e);
        }
    }

    public List<Integer> getAllUserIds() {
        logger.debug("Getting all user IDs");
        
        String sql = "SELECT DISTINCT userId FROM user_recommendations ORDER BY userId";
        
        try {
            List<Integer> userIds = hiveJdbcTemplate.query(
                    sql,
                    (rs, rowNum) -> rs.getInt("userId")
            );
            
            logger.debug("Found {} unique users", userIds.size());
            return userIds;
            
        } catch (Exception e) {
            logger.error("Error getting user IDs: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to get user IDs: " + e.getMessage(), e);
        }
    }

    public long getRecommendationCount() {
        logger.debug("Getting total recommendation count");
        
        String sql = "SELECT COUNT(*) as cnt FROM user_recommendations";
        
        try {
            Long count = hiveJdbcTemplate.queryForObject(
                    sql,
                    Long.class
            );
            
            logger.debug("Total recommendations: {}", count);
            return count != null ? count : 0L;
            
        } catch (Exception e) {
            logger.error("Error getting recommendation count: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to get recommendation count: " + e.getMessage(), e);
        }
    }

    private static class RecommendationRowMapper implements RowMapper<Recommendation> {
        @Override
        public Recommendation mapRow(ResultSet rs, int rowNum) throws SQLException {
            return Recommendation.builder()
                    .userId(rs.getInt("userId"))
                    .movieId(rs.getInt("movieId"))
                    .score(rs.getDouble("score"))
                    .rank(rowNum + 1)
                    .build();
        }
    }

    private static class MovieRowMapper implements RowMapper<Movie> {
        @Override
        public Movie mapRow(ResultSet rs, int rowNum) throws SQLException {
            Movie.MovieBuilder builder = Movie.builder()
                    .movieId(rs.getInt("movieId"));
            
            try {
                builder.avgRating(rs.getDouble("avg_rating"));
            } catch (SQLException e) {
                builder.avgRating(null);
            }
            
            try {
                builder.ratingCount(rs.getLong("rating_count"));
            } catch (SQLException e) {
                builder.ratingCount(null);
            }
            
            return builder.build();
        }
    }
}
