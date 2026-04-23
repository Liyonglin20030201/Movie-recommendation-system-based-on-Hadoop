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
public class Recommendation implements Serializable {

    @JsonProperty("user_id")
    private Integer userId;

    @JsonProperty("movie_id")
    private Integer movieId;

    @JsonProperty("score")
    private Double score;

    @JsonProperty("title")
    private String title;

    @JsonProperty("genres")
    private String genres;

    @JsonProperty("rank")
    private Integer rank;
}
