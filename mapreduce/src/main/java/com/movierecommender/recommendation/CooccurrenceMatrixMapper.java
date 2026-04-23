package com.movierecommender.recommendation;

import com.movierecommender.writable.RatingWritable;
import org.apache.avro.generic.GenericRecord;
import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.mapreduce.Mapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class CooccurrenceMatrixMapper extends Mapper<Object, GenericRecord, IntWritable, RatingWritable> {
    private static final Logger logger = LoggerFactory.getLogger(CooccurrenceMatrixMapper.class);
    private final IntWritable userIdWritable = new IntWritable();
    private final RatingWritable ratingWritable = new RatingWritable();

    @Override
    protected void map(Object key, GenericRecord value, Context context) throws IOException, InterruptedException {
        try {
            int userId = (int) value.get("userId");
            int movieId = (int) value.get("movieId");
            double rating = (double) value.get("rating");
            long timestamp = (long) value.get("timestamp");

            userIdWritable.set(userId);
            ratingWritable.setUserId(userId);
            ratingWritable.setMovieId(movieId);
            ratingWritable.setRating(rating);
            ratingWritable.setTimestamp(timestamp);

            context.write(userIdWritable, ratingWritable);

        } catch (Exception e) {
            logger.warn("Failed to process record: {}", value, e);
        }
    }
}
