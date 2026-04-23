package com.movierecommender.recommendation;

import org.apache.hadoop.io.DoubleWritable;
import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class JoinAndScoreReducer extends Reducer<IntWritable, Text, Text, DoubleWritable> {
    private static final Logger logger = LoggerFactory.getLogger(JoinAndScoreReducer.class);
    private final Text outputKey = new Text();
    private final DoubleWritable outputValue = new DoubleWritable();

    @Override
    protected void reduce(IntWritable key, Iterable<Text> values, Context context) throws IOException, InterruptedException {
        List<RatingInfo> userRatings = new ArrayList<>();
        List<CooccurrenceInfo> cooccurrences = new ArrayList<>();

        for (Text value : values) {
            String[] parts = value.toString().split(",");
            if (parts.length < 3) {
                continue;
            }

            String type = parts[0];
            try {
                if ("R".equals(type)) {
                    int userId = Integer.parseInt(parts[1]);
                    double rating = Double.parseDouble(parts[2]);
                    userRatings.add(new RatingInfo(userId, rating));
                } else if ("C".equals(type)) {
                    int otherMovieId = Integer.parseInt(parts[1]);
                    int count = Integer.parseInt(parts[2]);
                    cooccurrences.add(new CooccurrenceInfo(otherMovieId, count));
                }
            } catch (NumberFormatException e) {
                logger.warn("Failed to parse value: {}", value);
            }
        }

        if (userRatings.isEmpty() || cooccurrences.isEmpty()) {
            return;
        }

        for (RatingInfo userRating : userRatings) {
            for (CooccurrenceInfo cooccurrence : cooccurrences) {
                double score = userRating.rating * cooccurrence.count;

                outputKey.set(userRating.userId + "," + cooccurrence.otherMovieId);
                outputValue.set(score);
                context.write(outputKey, outputValue);
            }
        }
    }

    private static class RatingInfo {
        int userId;
        double rating;

        RatingInfo(int userId, double rating) {
            this.userId = userId;
            this.rating = rating;
        }
    }

    private static class CooccurrenceInfo {
        int otherMovieId;
        int count;

        CooccurrenceInfo(int otherMovieId, int count) {
            this.otherMovieId = otherMovieId;
            this.count = count;
        }
    }
}
