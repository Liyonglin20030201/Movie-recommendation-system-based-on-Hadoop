package com.movierecommender.recommendation;

import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class Top10RecommendationMapper extends Mapper<LongWritable, Text, IntWritable, Text> {
    private static final Logger logger = LoggerFactory.getLogger(Top10RecommendationMapper.class);
    private final IntWritable userIdWritable = new IntWritable();
    private final Text outputValue = new Text();

    @Override
    protected void map(LongWritable key, Text value, Context context) throws IOException, InterruptedException {
        String line = value.toString().trim();

        if (line.isEmpty()) {
            return;
        }

        String[] parts = line.split("\\s+");
        if (parts.length < 2) {
            logger.warn("Invalid recommendation record: {}", line);
            return;
        }

        try {
            String[] userMovie = parts[0].split(",");
            if (userMovie.length < 2) {
                logger.warn("Invalid user-movie pair: {}", parts[0]);
                return;
            }

            int userId = Integer.parseInt(userMovie[0].trim());
            int movieId = Integer.parseInt(userMovie[1].trim());
            double score = Double.parseDouble(parts[1].trim());

            if (userId <= 0 || movieId <= 0) {
                logger.warn("Invalid user/movie ID: user={}, movie={}", userId, movieId);
                return;
            }

            userIdWritable.set(userId);
            outputValue.set(movieId + "," + score);
            context.write(userIdWritable, outputValue);

        } catch (NumberFormatException e) {
            logger.warn("Failed to parse recommendation record: {}", line, e);
        }
    }
}
