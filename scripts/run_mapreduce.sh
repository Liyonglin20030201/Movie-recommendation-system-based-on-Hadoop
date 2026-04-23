#!/bin/bash

# Movie Recommendation System - MapReduce Pipeline Script
# This script runs the complete MapReduce pipeline for movie recommendations

# Configuration
HADOOP_HOME=${HADOOP_HOME:-/opt/hadoop}
PROJECT_DIR="$(dirname "$0")/.."
JAR_FILE="$PROJECT_DIR/mapreduce/target/mapreduce-1.0.0.jar"

# HDFS Paths
HDFS_RAW="/user/hadoop/movie_ratings/raw"
HDFS_CLEANED="/user/hadoop/movie_ratings/cleaned"
HDFS_COOCCURRENCE="/user/hadoop/movie_ratings/cooccurrence"
HDFS_TEMP="/user/hadoop/movie_ratings/temp"
HDFS_RECOMMENDATIONS="/user/hadoop/movie_ratings/recommendations"

# Check Hadoop home
if [ ! -d "$HADOOP_HOME" ]; then
    echo "ERROR: HADOOP_HOME not found at $HADOOP_HOME"
    echo "Please set HADOOP_HOME environment variable"
    exit 1
fi

# Check jar file
if [ ! -f "$JAR_FILE" ]; then
    echo "ERROR: Jar file not found at $JAR_FILE"
    echo "Please run 'mvn clean package' first"
    exit 1
fi

# Hadoop command
HADOOP_CMD="$HADOOP_HOME/bin/hadoop"

echo "=========================================="
echo "  Movie Recommendation System"
echo "  MapReduce Pipeline"
echo "=========================================="
echo "Hadoop Home: $HADOOP_HOME"
echo "Jar File: $JAR_FILE"
echo ""
echo "HDFS Paths:"
echo "  Raw Data: $HDFS_RAW"
echo "  Cleaned Data: $HDFS_CLEANED"
echo "  Cooccurrence Matrix: $HDFS_COOCCURRENCE"
echo "  Recommendations: $HDFS_RECOMMENDATIONS"
echo ""

# Step 1: Data Preprocessing
echo "=========================================="
echo "Step 1: Data Preprocessing"
echo "=========================================="
echo "Input: $HDFS_RAW"
echo "Output: $HDFS_CLEANED"
echo ""

# Remove old output
echo "Removing old output directory..."
$HADOOP_CMD fs -rm -r -f "$HDFS_CLEANED" 2>/dev/null

echo "Running DataPreprocessingDriver..."
$HADOOP_CMD jar "$JAR_FILE" \
    com.movierecommender.preprocessing.DataPreprocessingDriver \
    "$HDFS_RAW" \
    "$HDFS_CLEANED"

if [ $? -ne 0 ]; then
    echo "ERROR: Data Preprocessing failed"
    exit 1
fi
echo "Step 1 completed successfully!"
echo ""

# Step 2: Cooccurrence Matrix Calculation
echo "=========================================="
echo "Step 2: Cooccurrence Matrix Calculation"
echo "=========================================="
echo "Input: $HDFS_CLEANED"
echo "Output: $HDFS_COOCCURRENCE"
echo ""

# Remove old output
echo "Removing old output directory..."
$HADOOP_CMD fs -rm -r -f "$HDFS_COOCCURRENCE" 2>/dev/null

echo "Running CooccurrenceMatrixDriver..."
$HADOOP_CMD jar "$JAR_FILE" \
    com.movierecommender.recommendation.CooccurrenceMatrixDriver \
    "$HDFS_CLEANED" \
    "$HDFS_COOCCURRENCE"

if [ $? -ne 0 ]; then
    echo "ERROR: Cooccurrence Matrix Calculation failed"
    exit 1
fi
echo "Step 2 completed successfully!"
echo ""

# Step 3: Recommendation Score Calculation
echo "=========================================="
echo "Step 3: Recommendation Score Calculation"
echo "=========================================="
echo "Ratings Input: $HDFS_CLEANED"
echo "Cooccurrence Input: $HDFS_COOCCURRENCE"
echo "Output: $HDFS_RECOMMENDATIONS"
echo ""

# Remove old output
echo "Removing old output directories..."
$HADOOP_CMD fs -rm -r -f "$HDFS_TEMP" 2>/dev/null
$HADOOP_CMD fs -rm -r -f "$HDFS_RECOMMENDATIONS" 2>/dev/null

echo "Running RecommendationScoreDriver..."
$HADOOP_CMD jar "$JAR_FILE" \
    com.movierecommender.recommendation.RecommendationScoreDriver \
    "$HDFS_CLEANED" \
    "$HDFS_COOCCURRENCE" \
    "$HDFS_TEMP" \
    "$HDFS_RECOMMENDATIONS"

if [ $? -ne 0 ]; then
    echo "ERROR: Recommendation Score Calculation failed"
    exit 1
fi
echo "Step 3 completed successfully!"
echo ""

# Verify results
echo "=========================================="
echo "Verifying Results"
echo "=========================================="
echo ""

echo "Cleaned data count:"
$HADOOP_CMD fs -cat "$HDFS_CLEANED/part*" 2>/dev/null | wc -l || echo "N/A (Parquet format)"

echo ""
echo "Cooccurrence matrix count:"
$HADOOP_CMD fs -cat "$HDFS_COOCCURRENCE/part*" 2>/dev/null | wc -l

echo ""
echo "Recommendations count:"
$HADOOP_CMD fs -cat "$HDFS_RECOMMENDATIONS/part*" 2>/dev/null | wc -l

echo ""
echo "Sample recommendations (first 10 lines):"
$HADOOP_CMD fs -cat "$HDFS_RECOMMENDATIONS/part*" 2>/dev/null | head -10

echo ""
echo "=========================================="
echo "MapReduce Pipeline Completed Successfully!"
echo "=========================================="
echo "Next steps:"
echo "1. Create Hive tables: hive -f hive/create_tables.hql"
echo "2. Start Spring Boot API: cd springboot && mvn spring-boot:run"
echo "3. Open frontend/index.html in browser"
echo ""
