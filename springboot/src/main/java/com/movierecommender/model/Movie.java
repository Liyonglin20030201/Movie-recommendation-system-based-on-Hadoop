package com.movierecommender.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Movie implements Serializable {

    @JsonProperty("movie_id")
    private Integer movieId;

    @JsonProperty("title")
    private String title;

    @JsonProperty("genres")
    private String genres;

    @JsonProperty("avg_rating")
    private Double avgRating;

    @JsonProperty("rating_count")
    private Long ratingCount;
}
