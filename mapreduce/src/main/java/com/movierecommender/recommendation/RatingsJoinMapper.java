package com.movierecommender.recommendation;

import org.apache.avro.generic.GenericRecord;
import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class RatingsJoinMapper extends Mapper<Object, GenericRecord, IntWritable, Text> {
    private static final Logger logger = LoggerFactory.getLogger(RatingsJoinMapper.class);
    private final IntWritable movieIdWritable = new IntWritable();
    private final Text outputValue = new Text();

    @Override
    protected void map(Object key, GenericRecord value, Context context) throws IOException, InterruptedException {
        try {
            int userId = (int) value.get("userId");
            int movieId = (int) value.get("movieId");
            double rating = (double) value.get("rating");

            movieIdWritable.set(movieId);
            outputValue.set("R," + userId + "," + rating);

            context.write(movieIdWritable, outputValue);

        } catch (Exception e) {
            logger.warn("Failed to process rating record: {}", value, e);
        }
    }
}
