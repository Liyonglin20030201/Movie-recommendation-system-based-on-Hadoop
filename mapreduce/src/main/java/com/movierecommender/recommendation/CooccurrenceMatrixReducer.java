package com.movierecommender.recommendation;

import com.movierecommender.writable.MoviePairWritable;
import com.movierecommender.writable.RatingWritable;
import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.mapreduce.Reducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CooccurrenceMatrixReducer extends Reducer<IntWritable, RatingWritable, MoviePairWritable, IntWritable> {
    private static final Logger logger = LoggerFactory.getLogger(CooccurrenceMatrixReducer.class);
    private static final IntWritable ONE = new IntWritable(1);
    private final MoviePairWritable moviePair = new MoviePairWritable();

    @Override
    protected void reduce(IntWritable key, Iterable<RatingWritable> values, Context context) throws IOException, InterruptedException {
        List<RatingWritable> userRatings = new ArrayList<>();

        for (RatingWritable value : values) {
            userRatings.add(new RatingWritable(
                    value.getUserId(),
                    value.getMovieId(),
                    value.getRating(),
                    value.getTimestamp()
            ));
        }

        if (userRatings.size() < 2) {
            return;
        }

        for (int i = 0; i < userRatings.size(); i++) {
            for (int j = i + 1; j < userRatings.size(); j++) {
                RatingWritable r1 = userRatings.get(i);
                RatingWritable r2 = userRatings.get(j);

                moviePair = new MoviePairWritable(r1.getMovieId(), r2.getMovieId());
                context.write(moviePair, ONE);
            }
        }
    }
}
