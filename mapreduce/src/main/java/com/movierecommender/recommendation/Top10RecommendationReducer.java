package com.movierecommender.recommendation;

import org.apache.hadoop.io.DoubleWritable;
import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

public class Top10RecommendationReducer extends Reducer<IntWritable, Text, Text, DoubleWritable> {
    private static final Logger logger = LoggerFactory.getLogger(Top10RecommendationReducer.class);
    private static final int TOP_N = 10;
    private final Text outputKey = new Text();
    private final DoubleWritable outputValue = new DoubleWritable();

    @Override
    protected void reduce(IntWritable key, Iterable<Text> values, Context context) throws IOException, InterruptedException {
        int userId = key.get();

        Map<Integer, Double> movieScores = new HashMap<>();

        for (Text value : values) {
            String[] parts = value.toString().split(",");
            if (parts.length < 2) {
                continue;
            }

            try {
                int movieId = Integer.parseInt(parts[0].trim());
                double score = Double.parseDouble(parts[1].trim());

                movieScores.merge(movieId, score, Double::sum);

            } catch (NumberFormatException e) {
                logger.warn("Failed to parse value: {}", value);
            }
        }

        if (movieScores.isEmpty()) {
            return;
        }

        PriorityQueue<Map.Entry<Integer, Double>> minHeap = new PriorityQueue<>(
                TOP_N,
                Comparator.comparingDouble(Map.Entry::getValue)
        );

        for (Map.Entry<Integer, Double> entry : movieScores.entrySet()) {
            if (minHeap.size() < TOP_N) {
                minHeap.offer(entry);
            } else if (entry.getValue() > minHeap.peek().getValue()) {
                minHeap.poll();
                minHeap.offer(entry);
            }
        }

        List<Map.Entry<Integer, Double>> topRecommendations = new ArrayList<>(minHeap);
        topRecommendations.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));

        for (Map.Entry<Integer, Double> entry : topRecommendations) {
            outputKey.set(userId + "," + entry.getKey());
            outputValue.set(entry.getValue());
            context.write(outputKey, outputValue);
        }
    }
}
