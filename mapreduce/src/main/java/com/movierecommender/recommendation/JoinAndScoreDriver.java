package com.movierecommender.recommendation;

import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.DoubleWritable;
import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.lib.input.MultipleInputs;
import org.apache.hadoop.mapreduce.lib.input.TextInputFormat;
import org.apache.parquet.avro.AvroParquetInputFormat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class JoinAndScoreDriver {
    private static final Logger logger = LoggerFactory.getLogger(JoinAndScoreDriver.class);

    public static final Text RATINGS_TAG = new Text("R");
    public static final Text COOCCURRENCE_TAG = new Text("C");

    public static boolean run(Configuration conf, String[] args) throws Exception {
        if (args.length < 3) {
            System.err.println("Usage: JoinAndScoreDriver <ratings_input> <cooccurrence_input> <output_path>");
            return false;
        }

        String ratingsInput = args[0];
        String cooccurrenceInput = args[1];
        String outputPath = args[2];

        logger.info("Starting Join and Score Calculation Job");
        logger.info("Ratings input: {}", ratingsInput);
        logger.info("Cooccurrence input: {}", cooccurrenceInput);
        logger.info("Output path: {}", outputPath);

        Job job = Job.getInstance(conf, "Join and Score Calculation");
        job.setJarByClass(JoinAndScoreDriver.class);

        MultipleInputs.addInputPath(job, new Path(ratingsInput), AvroParquetInputFormat.class, RatingsJoinMapper.class);
        MultipleInputs.addInputPath(job, new Path(cooccurrenceInput), TextInputFormat.class, CooccurrenceJoinMapper.class);

        job.setReducerClass(JoinAndScoreReducer.class);

        job.setMapOutputKeyClass(IntWritable.class);
        job.setMapOutputValueClass(Text.class);

        job.setOutputKeyClass(Text.class);
        job.setOutputValueClass(DoubleWritable.class);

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
