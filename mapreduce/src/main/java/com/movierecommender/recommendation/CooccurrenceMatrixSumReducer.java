package com.movierecommender.recommendation;

import com.movierecommender.writable.MoviePairWritable;
import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.mapreduce.Reducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class CooccurrenceMatrixSumReducer extends Reducer<MoviePairWritable, IntWritable, MoviePairWritable, IntWritable> {
    private static final Logger logger = LoggerFactory.getLogger(CooccurrenceMatrixSumReducer.class);
    private final IntWritable sumWritable = new IntWritable();

    @Override
    protected void reduce(MoviePairWritable key, Iterable<IntWritable> values, Context context) throws IOException, InterruptedException {
        int sum = 0;
        for (IntWritable value : values) {
            sum += value.get();
        }
        sumWritable.set(sum);
        context.write(key, sumWritable);
    }
}
