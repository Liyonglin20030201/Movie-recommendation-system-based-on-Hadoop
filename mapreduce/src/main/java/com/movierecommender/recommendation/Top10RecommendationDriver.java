package com.movierecommender.recommendation;

import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.DoubleWritable;
import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.lib.input.TextInputFormat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Top10RecommendationDriver {
    private static final Logger logger = LoggerFactory.getLogger(Top10RecommendationDriver.class);

    public static boolean run(Configuration conf, String[] args) throws Exception {
        if (args.length < 2) {
            System.err.println("Usage: Top10RecommendationDriver <input_path> <output_path>");
            return false;
        }

        String inputPath = args[0];
        String outputPath = args[1];

        logger.info("Starting Top 10 Recommendation Selection Job");
        logger.info("Input path: {}", inputPath);
        logger.info("Output path: {}", outputPath);

        Job job = Job.getInstance(conf, "Top 10 Recommendation Selection");
        job.setJarByClass(Top10RecommendationDriver.class);

        job.setMapperClass(Top10RecommendationMapper.class);
        job.setReducerClass(Top10RecommendationReducer.class);

        job.setMapOutputKeyClass(IntWritable.class);
        job.setMapOutputValueClass(Text.class);

        job.setOutputKeyClass(Text.class);
        job.setOutputValueClass(DoubleWritable.class);

        job.setInputFormatClass(TextInputFormat.class);
        TextInputFormat.addInputPath(job, new Path(inputPath));

        org.apache.hadoop.mapreduce.lib.output.TextOutputFormat.setOutputPath(job, new Path(outputPath));
        job.setOutputFormatClass(org.apache.hadoop.mapreduce.lib.output.TextOutputFormat.class);

        job.setNumReduceTasks(5);

        return job.waitForCompletion(true);
    }

    public static void main(String[] args) throws Exception {
        Configuration conf = new Configuration();
        System.exit(run(conf, args) ? 0 : 1);
    }
}
