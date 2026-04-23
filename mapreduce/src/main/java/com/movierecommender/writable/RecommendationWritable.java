package com.movierecommender.writable;

import org.apache.hadoop.io.WritableComparable;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public class RecommendationWritable implements WritableComparable<RecommendationWritable> {
    private int userId;
    private int movieId;
    private double score;

    public RecommendationWritable() {
    }

    public RecommendationWritable(int userId, int movieId, double score) {
        this.userId = userId;
        this.movieId = movieId;
        this.score = score;
    }

    @Override
    public void write(DataOutput out) throws IOException {
        out.writeInt(userId);
        out.writeInt(movieId);
        out.writeDouble(score);
    }

    @Override
    public void readFields(DataInput in) throws IOException {
        userId = in.readInt();
        movieId = in.readInt();
        score = in.readDouble();
    }

    @Override
    public int compareTo(RecommendationWritable other) {
        int result = Integer.compare(this.userId, other.userId);
        if (result != 0) {
            return result;
        }
        result = Double.compare(other.score, this.score);
        if (result != 0) {
            return result;
        }
        return Integer.compare(this.movieId, other.movieId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RecommendationWritable that = (RecommendationWritable) o;
        return userId == that.userId &&
                movieId == that.movieId &&
                Double.compare(that.score, score) == 0;
    }

    @Override
    public int hashCode() {
        int result;
        long temp;
        result = userId;
        result = 31 * result + movieId;
        temp = Double.doubleToLongBits(score);
        result = 31 * result + (int) (temp ^ (temp >>> 32));
        return result;
    }

    @Override
    public String toString() {
        return userId + "," + movieId + "," + score;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getMovieId() {
        return movieId;
    }

    public void setMovieId(int movieId) {
        this.movieId = movieId;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }
}
