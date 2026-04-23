package com.movierecommender.writable;

import org.apache.hadoop.io.WritableComparable;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public class RatingWritable implements WritableComparable<RatingWritable> {
    private int userId;
    private int movieId;
    private double rating;
    private long timestamp;

    public RatingWritable() {
    }

    public RatingWritable(int userId, int movieId, double rating, long timestamp) {
        this.userId = userId;
        this.movieId = movieId;
        this.rating = rating;
        this.timestamp = timestamp;
    }

    @Override
    public void write(DataOutput out) throws IOException {
        out.writeInt(userId);
        out.writeInt(movieId);
        out.writeDouble(rating);
        out.writeLong(timestamp);
    }

    @Override
    public void readFields(DataInput in) throws IOException {
        userId = in.readInt();
        movieId = in.readInt();
        rating = in.readDouble();
        timestamp = in.readLong();
    }

    @Override
    public int compareTo(RatingWritable other) {
        int result = Integer.compare(this.userId, other.userId);
        if (result != 0) {
            return result;
        }
        result = Integer.compare(this.movieId, other.movieId);
        if (result != 0) {
            return result;
        }
        return Double.compare(this.rating, other.rating);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RatingWritable that = (RatingWritable) o;
        return userId == that.userId &&
                movieId == that.movieId &&
                Double.compare(that.rating, rating) == 0 &&
                timestamp == that.timestamp;
    }

    @Override
    public int hashCode() {
        int result;
        long temp;
        result = userId;
        result = 31 * result + movieId;
        temp = Double.doubleToLongBits(rating);
        result = 31 * result + (int) (temp ^ (temp >>> 32));
        result = 31 * result + (int) (timestamp ^ (timestamp >>> 32));
        return result;
    }

    @Override
    public String toString() {
        return userId + "," + movieId + "," + rating + "," + timestamp;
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

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
