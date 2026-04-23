package com.movierecommender.recommendation;

import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.fs.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RecommendationScoreDriver {
    private static final Logger logger = LoggerFactory.getLogger(RecommendationScoreDriver.class);

    public static boolean run(Configuration conf, String[] args) throws Exception {
        if (args.length < 4) {
            System.err.println("Usage: RecommendationScoreDriver <ratings_input> <cooccurrence_input> <temp_output> <final_output>");
            System.err.println("Example: RecommendationScoreDriver hdfs://localhost:9000/user/hadoop/movie_ratings/cleaned hdfs://localhost:9000/user/hadoop/movie_ratings/cooccurrence hdfs://localhost:9000/user/hadoop/movie_ratings/temp hdfs://localhost:9000/user/hadoop/movie_ratings/recommendations");
            return false;
        }

        String ratingsInput = args[0];
        String cooccurrenceInput = args[1];
        String tempOutput = args[2];
        String finalOutput = args[3];

        logger.info("Starting Recommendation Score Calculation Pipeline");
        logger.info("Ratings input: {}", ratingsInput);
        logger.info("Cooccurrence input: {}", cooccurrenceInput);
        logger.info("Temp output: {}", tempOutput);
        logger.info("Final output: {}", finalOutput);

        FileSystem fs = FileSystem.get(conf);

        Path tempPath = new Path(tempOutput);
        if (fs.exists(tempPath)) {
            logger.info("Deleting existing temp directory: {}", tempOutput);
            fs.delete(tempPath, true);
        }

        Path finalPath = new Path(finalOutput);
        if (fs.exists(finalPath)) {
            logger.info("Deleting existing final output directory: {}", finalOutput);
            fs.delete(finalPath, true);
        }

        logger.info("Step 1: Running Join and Score Calculation");
        boolean step1Success = JoinAndScoreDriver.run(conf, new String[]{ratingsInput, cooccurrenceInput, tempOutput});
        if (!step1Success) {
            logger.error("Step 1 (Join and Score Calculation) failed");
            return false;
        }

        logger.info("Step 2: Running Top 10 Recommendation Selection");
        boolean step2Success = Top10RecommendationDriver.run(conf, new String[]{tempOutput, finalOutput});
        if (!step2Success) {
            logger.error("Step 2 (Top 10 Recommendation Selection) failed");
            return false;
        }

        logger.info("Deleting temporary directory: {}", tempOutput);
        fs.delete(tempPath, true);

        logger.info("Recommendation Score Calculation Pipeline completed successfully");
        return true;
    }

    public static void main(String[] args) throws Exception {
        Configuration conf = new Configuration();
        System.exit(run(conf, args) ? 0 : 1);
    }
}
