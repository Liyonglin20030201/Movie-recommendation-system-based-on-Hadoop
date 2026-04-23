package com.movierecommender.writable;

import org.apache.hadoop.io.WritableComparable;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public class MoviePairWritable implements WritableComparable<MoviePairWritable> {
    private int movieId1;
    private int movieId2;

    public MoviePairWritable() {
    }

    public MoviePairWritable(int movieId1, int movieId2) {
        if (movieId1 < movieId2) {
            this.movieId1 = movieId1;
            this.movieId2 = movieId2;
        } else {
            this.movieId1 = movieId2;
            this.movieId2 = movieId1;
        }
    }

    @Override
    public void write(DataOutput out) throws IOException {
        out.writeInt(movieId1);
        out.writeInt(movieId2);
    }

    @Override
    public void readFields(DataInput in) throws IOException {
        movieId1 = in.readInt();
        movieId2 = in.readInt();
    }

    @Override
    public int compareTo(MoviePairWritable other) {
        int result = Integer.compare(this.movieId1, other.movieId1);
        if (result != 0) {
            return result;
        }
        return Integer.compare(this.movieId2, other.movieId2);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MoviePairWritable that = (MoviePairWritable) o;
        return movieId1 == that.movieId1 &&
                movieId2 == that.movieId2;
    }

    @Override
    public int hashCode() {
        int result = movieId1;
        result = 31 * result + movieId2;
        return result;
    }

    @Override
    public String toString() {
        return movieId1 + "," + movieId2;
    }

    public int getMovieId1() {
        return movieId1;
    }

    public void setMovieId1(int movieId1) {
        this.movieId1 = movieId1;
    }

    public int getMovieId2() {
        return movieId2;
    }

    public void setMovieId2(int movieId2) {
        this.movieId2 = movieId2;
    }
}
