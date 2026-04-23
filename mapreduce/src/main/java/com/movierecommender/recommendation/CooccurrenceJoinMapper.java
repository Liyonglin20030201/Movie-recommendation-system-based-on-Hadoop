package com.movierecommender.recommendation;

import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class CooccurrenceJoinMapper extends Mapper<LongWritable, Text, IntWritable, Text> {
    private static final Logger logger = LoggerFactory.getLogger(CooccurrenceJoinMapper.class);
    private final IntWritable movieIdWritable = new IntWritable();
    private final Text outputValue = new Text();

    @Override
    protected void map(LongWritable key, Text value, Context context) throws IOException, InterruptedException {
        String line = value.toString().trim();

        if (line.isEmpty()) {
            return;
        }

        String[] parts = line.split("\\s+");
        if (parts.length < 2) {
            logger.warn("Invalid cooccurrence record: {}", line);
            return;
        }

        try {
            String[] movieIds = parts[0].split(",");
            if (movieIds.length < 2) {
                logger.warn("Invalid movie pair: {}", parts[0]);
                return;
            }

            int movieId1 = Integer.parseInt(movieIds[0].trim());
            int movieId2 = Integer.parseInt(movieIds[1].trim());
            int count = Integer.parseInt(parts[1].trim());

            if (movieId1 <= 0 || movieId2 <= 0 || count <= 0) {
                logger.warn("Invalid cooccurrence values: movie1={}, movie2={}, count={}", movieId1, movieId2, count);
                return;
            }

            movieIdWritable.set(movieId1);
            outputValue.set("C," + movieId2 + "," + count);
            context.write(movieIdWritable, outputValue);

            movieIdWritable.set(movieId2);
            outputValue.set("C," + movieId1 + "," + count);
            context.write(movieIdWritable, outputValue);

        } catch (NumberFormatException e) {
            logger.warn("Failed to parse cooccurrence record: {}", line, e);
        }
    }
}
