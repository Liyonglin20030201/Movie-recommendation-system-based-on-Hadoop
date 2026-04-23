package com.movierecommender.preprocessing;

import com.movierecommender.writable.RatingWritable;
import org.apache.avro.Schema;
import org.apache.avro.generic.GenericData;
import org.apache.avro.generic.GenericRecord;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.lib.input.SequenceFileInputFormat;
import org.apache.hadoop.mapreduce.lib.output.NullOutputFormat;
import org.apache.parquet.avro.AvroParquetOutputFormat;
import org.apache.parquet.hadoop.ParquetOutputFormat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class DataPreprocessingDriver {
    private static final Logger logger = LoggerFactory.getLogger(DataPreprocessingDriver.class);

    private static final Schema RATING_SCHEMA = new Schema.Parser().parse(
            "{\"type\": \"record\", " +
                    "\"name\": \"Rating\", " +
                    "\"namespace\": \"com.movierecommender.avro\", " +
                    "\"fields\": [" +
                    "{\"name\": \"userId\", \"type\": \"int\"}, " +
                    "{\"name\": \"movieId\", \"type\": \"int\"}, " +
                    "{\"name\": \"rating\", \"type\": \"double\"}, " +
                    "{\"name\": \"timestamp\", \"type\": \"long\"}" +
                    "]}"
    );

    public static class TextToRatingMapper extends Mapper<Object, Text, NullWritable, GenericRecord> {
        private static final NullWritable NULL_KEY = NullWritable.get();
        private static final String DELIMITER = ",";
        private static final int MIN_RATING = 0;
        private static final int MAX_RATING = 5;

        @Override
        protected void map(Object key, Text value, Context context) throws IOException, InterruptedException {
            String line = value.toString().trim();

            if (line.isEmpty()) {
                return;
            }

            String[] fields = line.split(DELIMITER);

            if (fields.length < 3) {
                return;
            }

            try {
                int userId = Integer.parseInt(fields[0].trim());
                int movieId = Integer.parseInt(fields[1].trim());
                double rating = Double.parseDouble(fields[2].trim());
                long timestamp = fields.length >= 4 ? Long.parseLong(fields[3].trim()) : 0L;

                if (userId <= 0 || movieId <= 0 || rating < MIN_RATING || rating > MAX_RATING) {
                    return;
                }

                GenericRecord record = new GenericData.Record(RATING_SCHEMA);
                record.put("userId", userId);
                record.put("movieId", movieId);
                record.put("rating", rating);
                record.put("timestamp", timestamp);

                context.write(NULL_KEY, record);

            } catch (NumberFormatException e) {
                logger.warn("Failed to parse record: {}", line);
            }
        }
    }

    public static boolean run(Configuration conf, String[] args) throws Exception {
        if (args.length < 2) {
            System.err.println("Usage: DataPreprocessingDriver <input_path> <output_path>");
            System.err.println("Example: DataPreprocessingDriver hdfs://localhost:9000/user/hadoop/movie_ratings/raw hdfs://localhost:9000/user/hadoop/movie_ratings/cleaned");
            return false;
        }

        String inputPath = args[0];
        String outputPath = args[1];

        logger.info("Starting Data Preprocessing Job");
        logger.info("Input path: {}", inputPath);
        logger.info("Output path: {}", outputPath);

        Job job = Job.getInstance(conf, "Data Preprocessing");
        job.setJarByClass(DataPreprocessingDriver.class);

        job.setMapperClass(TextToRatingMapper.class);
        job.setNumReduceTasks(0);

        job.setOutputKeyClass(NullWritable.class);
        job.setOutputValueClass(GenericRecord.class);

        job.setInputFormatClass(SequenceFileInputFormat.class);
        SequenceFileInputFormat.addInputPath(job, new Path(inputPath));

        job.setOutputFormatClass(AvroParquetOutputFormat.class);
        AvroParquetOutputFormat.setOutputPath(job, new Path(outputPath));
        AvroParquetOutputFormat.setSchema(job, RATING_SCHEMA);

        ParquetOutputFormat.setCompression(job, org.apache.parquet.hadoop.metadata.CompressionCodecName.SNAPPY);
        ParquetOutputFormat.setBlockSize(job, 128 * 1024 * 1024);
        ParquetOutputFormat.setPageSize(job, 1 * 1024 * 1024);

        return job.waitForCompletion(true);
    }

    public static void main(String[] args) throws Exception {
        Configuration conf = new Configuration();
        System.exit(run(conf, args) ? 0 : 1);
    }
}
