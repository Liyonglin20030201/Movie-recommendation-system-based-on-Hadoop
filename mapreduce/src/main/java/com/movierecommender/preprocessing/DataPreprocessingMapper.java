package com.movierecommender.preprocessing;

import com.movierecommender.writable.RatingWritable;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class DataPreprocessingMapper extends Mapper<LongWritable, Text, NullWritable, RatingWritable> {
    private static final Logger logger = LoggerFactory.getLogger(DataPreprocessingMapper.class);
    private static final NullWritable NULL_KEY = NullWritable.get();
    private static final String DELIMITER = ",";
    private static final int MIN_RATING = 0;
    private static final int MAX_RATING = 5;

    @Override
    protected void map(LongWritable key, Text value, Context context) throws IOException, InterruptedException {
        String line = value.toString().trim();
        
        if (line.isEmpty()) {
            return;
        }

        String[] fields = line.split(DELIMITER);
        
        if (fields.length < 3) {
            logger.warn("Invalid record (insufficient fields): {}", line);
            return;
        }

        try {
            int userId = parseInteger(fields[0].trim());
            int movieId = parseInteger(fields[1].trim());
            double rating = parseDouble(fields[2].trim());
            long timestamp = fields.length >= 4 ? parseLong(fields[3].trim()) : 0L;

            if (userId <= 0) {
                logger.warn("Invalid user ID: {}", userId);
                return;
            }

            if (movieId <= 0) {
                logger.warn("Invalid movie ID: {}", movieId);
                return;
            }

            if (rating < MIN_RATING || rating > MAX_RATING) {
                logger.warn("Invalid rating value: {} (must be between {} and {})", rating, MIN_RATING, MAX_RATING);
                return;
            }

            RatingWritable ratingWritable = new RatingWritable(userId, movieId, rating, timestamp);
            context.write(NULL_KEY, ratingWritable);

        } catch (NumberFormatException e) {
            logger.warn("Failed to parse record: {}, error: {}", line, e.getMessage());
        }
    }

    private int parseInteger(String value) throws NumberFormatException {
        return Integer.parseInt(value);
    }

    private double parseDouble(String value) throws NumberFormatException {
        return Double.parseDouble(value);
    }

    private long parseLong(String value) throws NumberFormatException {
        return Long.parseLong(value);
    }
}
