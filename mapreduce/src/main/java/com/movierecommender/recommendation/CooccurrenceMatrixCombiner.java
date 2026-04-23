package com.movierecommender.recommendation;

import com.movierecommender.writable.MoviePairWritable;
import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.mapreduce.Reducer;

import java.io.IOException;

public class CooccurrenceMatrixCombiner extends Reducer<MoviePairWritable, IntWritable, MoviePairWritable, IntWritable> {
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
