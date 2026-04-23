-- Hive tables for Movie Recommendation System

-- Create database if not exists
CREATE DATABASE IF NOT EXISTS movie_recommender;

USE movie_recommender;

-- Drop tables if they exist
DROP TABLE IF EXISTS movie_ratings_raw;
DROP TABLE IF EXISTS movie_ratings_cleaned;
DROP TABLE IF EXISTS cooccurrence_matrix;
DROP TABLE IF EXISTS user_recommendations;

-- External table for raw rating data (SequenceFile format from Flume)
CREATE EXTERNAL TABLE IF NOT EXISTS movie_ratings_raw (
    line STRING
)
STORED AS SEQUENCEFILE
LOCATION '/user/hadoop/movie_ratings/raw';

-- External table for cleaned rating data (Parquet format)
CREATE EXTERNAL TABLE IF NOT EXISTS movie_ratings_cleaned (
    userId INT,
    movieId INT,
    rating DOUBLE,
    timestamp BIGINT
)
STORED AS PARQUET
LOCATION '/user/hadoop/movie_ratings/cleaned';

-- External table for cooccurrence matrix
CREATE EXTERNAL TABLE IF NOT EXISTS cooccurrence_matrix (
    movieId1 INT,
    movieId2 INT,
    count INT
)
ROW FORMAT DELIMITED
FIELDS TERMINATED BY ','
COLLECTION ITEMS TERMINATED BY '\t'
LOCATION '/user/hadoop/movie_ratings/cooccurrence';

-- External table for final recommendations (Top 10 per user)
CREATE EXTERNAL TABLE IF NOT EXISTS user_recommendations (
    userId INT,
    movieId INT,
    score DOUBLE
)
ROW FORMAT DELIMITED
FIELDS TERMINATED BY ','
COLLECTION ITEMS TERMINATED BY '\t'
LOCATION '/user/hadoop/movie_ratings/recommendations';

-- Create view for recommendations with movie details (if movie table exists)
CREATE VIEW IF NOT EXISTS user_recommendations_with_details AS
SELECT 
    r.userId,
    r.movieId,
    r.score,
    m.title,
    m.genres
FROM user_recommendations r
LEFT JOIN movies m ON r.movieId = m.movieId
ORDER BY r.userId, r.score DESC;

-- Create view for top rated movies
CREATE VIEW IF NOT EXISTS top_rated_movies AS
SELECT 
    movieId,
    AVG(rating) as avg_rating,
    COUNT(*) as rating_count
FROM movie_ratings_cleaned
GROUP BY movieId
HAVING rating_count >= 10
ORDER BY avg_rating DESC
LIMIT 100;

-- Create view for popular movies
CREATE VIEW IF NOT EXISTS popular_movies AS
SELECT 
    movieId,
    COUNT(*) as rating_count,
    AVG(rating) as avg_rating
FROM movie_ratings_cleaned
GROUP BY movieId
ORDER BY rating_count DESC
LIMIT 100;
