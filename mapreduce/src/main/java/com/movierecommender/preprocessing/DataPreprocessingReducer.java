package com.movierecommender.preprocessing;

import com.movierecommender.writable.RatingWritable;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.mapreduce.Reducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

public class DataPreprocessingReducer extends Reducer<NullWritable, RatingWritable, NullWritable, RatingWritable> {
    private static final Logger logger = LoggerFactory.getLogger(DataPreprocessingReducer.class);
    private static final NullWritable NULL_KEY = NullWritable.get();
    private Set<String> seenRecords;

    @Override
    protected void setup(Context context) throws IOException, InterruptedException {
        seenRecords = new HashSet<>();
    }

    @Override
    protected void reduce(NullWritable key, Iterable<RatingWritable> values, Context context) throws IOException, InterruptedException {
        for (RatingWritable value : values) {
            String recordKey = value.getUserId() + "_" + value.getMovieId();
            
            if (seenRecords.contains(recordKey)) {
                logger.debug("Duplicate record found: user={}, movie={}", value.getUserId(), value.getMovieId());
                continue;
            }
            
            seenRecords.add(recordKey);
            context.write(NULL_KEY, value);
        }
    }

    @Override
    protected void cleanup(Context context) throws IOException, InterruptedException {
        logger.info("Reducer processed {} unique records", seenRecords.size());
        seenRecords.clear();
    }
}
