package com.movierecommender.recommendation;

import com.movierecommender.writable.MoviePairWritable;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.mapreduce.Job;
import org.apache.parquet.avro.AvroParquetInputFormat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CooccurrenceMatrixDriver {
    private static final Logger logger = LoggerFactory.getLogger(CooccurrenceMatrixDriver.class);

    public static boolean run(Configuration conf, String[] args) throws Exception {
        if (args.length < 2) {
            System.err.println("Usage: CooccurrenceMatrixDriver <input_path> <output_path>");
            System.err.println("Example: CooccurrenceMatrixDriver hdfs://localhost:9000/user/hadoop/movie_ratings/cleaned hdfs://localhost:9000/user/hadoop/movie_ratings/cooccurrence");
            return false;
        }

        String inputPath = args[0];
        String outputPath = args[1];

        logger.info("Starting Cooccurrence Matrix Calculation Job");
        logger.info("Input path: {}", inputPath);
        logger.info("Output path: {}", outputPath);

        Job job = Job.getInstance(conf, "Cooccurrence Matrix Calculation");
        job.setJarByClass(CooccurrenceMatrixDriver.class);

        job.setMapperClass(CooccurrenceMatrixMapper.class);
        job.setCombinerClass(CooccurrenceMatrixCombiner.class);
        job.setReducerClass(CooccurrenceMatrixSumReducer.class);

        job.setMapOutputKeyClass(MoviePairWritable.class);
        job.setMapOutputValueClass(IntWritable.class);

        job.setOutputKeyClass(MoviePairWritable.class);
        job.setOutputValueClass(IntWritable.class);

        job.setInputFormatClass(AvroParquetInputFormat.class);
        AvroParquetInputFormat.addInputPath(job, new Path(inputPath));

        org.apache.hadoop.mapreduce.lib.output.TextOutputFormat.setOutputPath(job, new Path(outputPath));
        job.setOutputFormatClass(org.apache.hadoop.mapreduce.lib.output.TextOutputFormat.class);

        job.setNumReduceTasks(10);

        return job.waitForCompletion(true);
    }

    public static void main(String[] args) throws Exception {
        Configuration conf = new Configuration();
        System.exit(run(conf, args) ? 0 : 1);
    }
}
