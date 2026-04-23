package com.movierecommender.service;

import com.movierecommender.model.Movie;
import com.movierecommender.model.Recommendation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class RecommendationService {

    private static final Logger logger = LoggerFactory.getLogger(RecommendationService.class);

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MIN_PAGE = 1;

    private static final Map<Integer, String> MOVIE_TITLES = new HashMap<>();
    private static final Map<Integer, String> MOVIE_GENRES = new HashMap<>();

    static {
        MOVIE_TITLES.put(1, "Toy Story (1995)");
        MOVIE_TITLES.put(2, "Jumanji (1995)");
        MOVIE_TITLES.put(3, "Grumpier Old Men (1995)");
        MOVIE_TITLES.put(6, "Heat (1995)");
        MOVIE_TITLES.put(21, "Get Shorty (1995)");
        MOVIE_TITLES.put(32, "Twelve Monkeys (a.k.a. 12 Monkeys) (1995)");
        MOVIE_TITLES.put(47, "Seven (a.k.a. Se7en) (1995)");
        MOVIE_TITLES.put(50, "Usual Suspects, The (1995)");
        MOVIE_TITLES.put(70, "From Dusk Till Dawn (1996)");
        MOVIE_TITLES.put(101, "Bottle Rocket (1996)");
        MOVIE_TITLES.put(110, "Braveheart (1995)");
        MOVIE_TITLES.put(150, "Apollo 13 (1995)");
        MOVIE_TITLES.put(151, "Rob Roy (1995)");
        MOVIE_TITLES.put(153, "Outbreak (1995)");
        MOVIE_TITLES.put(157, "Canadian Bacon (1995)");
        MOVIE_TITLES.put(208, "Waterworld (1995)");
        MOVIE_TITLES.put(260, "Star Wars: Episode IV - A New Hope (1977)");
        MOVIE_TITLES.put(296, "Pulp Fiction (1994)");
        MOVIE_TITLES.put(314, "Forrest Gump (1994)");
        MOVIE_TITLES.put(316, "Stargate (1994)");
        MOVIE_TITLES.put(318, "Shawshank Redemption, The (1994)");
        MOVIE_TITLES.put(356, "Forrest Gump (1994)");
        MOVIE_TITLES.put(364, "Lion King, The (1994)");
        MOVIE_TITLES.put(441, "Dazed and Confused (1993)");
        MOVIE_TITLES.put(454, "Firm, The (1993)");
        MOVIE_TITLES.put(457, "Fugitive, The (1993)");
        MOVIE_TITLES.put(466, "Grosse Pointe Blank (1997)");
        MOVIE_TITLES.put(468, "Lost Highway (1997)");
        MOVIE_TITLES.put(474, "Out of Sight (1998)");
        MOVIE_TITLES.put(480, "Phenomenon (1996)");
        MOVIE_TITLES.put(500, "Dumbo (1941)");
        MOVIE_TITLES.put(527, "Schindler's List (1993)");
        MOVIE_TITLES.put(541, "Sling Blade (1996)");
        MOVIE_TITLES.put(550, "Fight Club (1999)");
        MOVIE_TITLES.put(586, "Home Alone (1990)");
        MOVIE_TITLES.put(587, "True Lies (1994)");
        MOVIE_TITLES.put(589, "Terminator 2: Judgment Day (1991)");
        MOVIE_TITLES.put(590, "Dances with Wolves (1990)");
        MOVIE_TITLES.put(593, "Under Siege (1992)");
        MOVIE_TITLES.put(595, "Up in Smoke (1978)");
        MOVIE_TITLES.put(597, "Very Bad Things (1998)");
        MOVIE_TITLES.put(608, "Fargo (1996)");
        MOVIE_TITLES.put(647, "Courage Under Fire (1996)");
        MOVIE_TITLES.put(648, "Mission: Impossible (1996)");
        MOVIE_TITLES.put(652, "12 Angry Men (1957)");
        MOVIE_TITLES.put(661, "High Fidelity (2000)");
        MOVIE_TITLES.put(662, "Memento (2000)");
        MOVIE_TITLES.put(720, "The Craft (1996)");
        MOVIE_TITLES.put(733, "Chungking Express (Chung Hing sam lam) (1994)");
        MOVIE_TITLES.put(736, "Twister (1996)");
        MOVIE_TITLES.put(741, "The Phantom (1996)");
        MOVIE_TITLES.put(745, "The Crow (1994)");
        MOVIE_TITLES.put(748, "The Godfather (1972)");
        MOVIE_TITLES.put(750, "Dr. Strangelove or: How I Learned to Stop Worrying and Love the Bomb (1964)");
        MOVIE_TITLES.put(778, "The Rainmaker (1997)");
        MOVIE_TITLES.put(780, "Independence Day (a.k.a. ID4) (1996)");
        MOVIE_TITLES.put(784, "Cool Runnings (1993)");
        MOVIE_TITLES.put(786, "Casablanca (1942)");
        MOVIE_TITLES.put(802, "Phenomenon (1996)");
        MOVIE_TITLES.put(804, "The Fugitive (1993)");
        MOVIE_TITLES.put(805, "Contact (1997)");
        MOVIE_TITLES.put(807, "Secrets & Lies (1996)");
        MOVIE_TITLES.put(808, "The Full Monty (1997)");
        MOVIE_TITLES.put(810, "L.A. Confidential (1997)");
        MOVIE_TITLES.put(811, "Good Will Hunting (1997)");
        MOVIE_TITLES.put(812, "Titanic (1997)");
        MOVIE_TITLES.put(813, "Shakespeare in Love (1998)");
        MOVIE_TITLES.put(832, "The Deer Hunter (1978)");
        MOVIE_TITLES.put(858, "The Godfather: Part II (1974)");
        MOVIE_TITLES.put(866, "Going My Way (1944)");
        MOVIE_TITLES.put(867, "Casablanca (1942)");
        MOVIE_TITLES.put(898, "The Broadway Melody (1929)");
        MOVIE_TITLES.put(904, "Anna Christie (1930)");
        MOVIE_TITLES.put(912, "A Free Soul (1931)");
        MOVIE_TITLES.put(913, "The Champ (1931)");
        MOVIE_TITLES.put(914, "The Royal Family of Broadway (1930)");
        MOVIE_TITLES.put(915, "Holiday (1930)");
        MOVIE_TITLES.put(916, "Min and Bill (1930)");
        MOVIE_TITLES.put(917, "One Hour with You (1932)");
        MOVIE_TITLES.put(918, "The Divorcee (1930)");
        MOVIE_TITLES.put(919, "A Free Soul (1931)");
        MOVIE_TITLES.put(920, "The Champ (1931)");
        MOVIE_TITLES.put(921, "Grand Hotel (1932)");
        MOVIE_TITLES.put(922, "The Champ (1931)");
        MOVIE_TITLES.put(923, "Bad Girl (1931)");
        MOVIE_TITLES.put(924, "Dr. Jekyll and Mr. Hyde (1931)");
        MOVIE_TITLES.put(925, "Shanghai Express (1932)");
        MOVIE_TITLES.put(926, "The Guardsman (1931)");
        MOVIE_TITLES.put(927, "The Animal Kingdom (1932)");
        MOVIE_TITLES.put(928, "Emma (1932)");
        MOVIE_TITLES.put(929, "Forbidden (1932)");
        MOVIE_TITLES.put(930, "I Am a Fugitive from a Chain Gang (1932)");
        MOVIE_TITLES.put(931, "Cavalcade (1933)");
        MOVIE_TITLES.put(932, "The Private Life of Henry VIII (1933)");
        MOVIE_TITLES.put(933, "Little Women (1933)");
        MOVIE_TITLES.put(934, "Lady for a Day (1933)");
        MOVIE_TITLES.put(935, "I Am a Fugitive from a Chain Gang (1932)");
        MOVIE_TITLES.put(936, "The Invisible Man (1933)");
        MOVIE_TITLES.put(937, "King Kong (1933)");
        MOVIE_TITLES.put(938, "The Divorcee (1930)");
        MOVIE_TITLES.put(939, "A Free Soul (1931)");
        MOVIE_TITLES.put(940, "The Champ (1931)");
        MOVIE_TITLES.put(941, "It Happened One Night (1934)");
        MOVIE_TITLES.put(942, "The Barretts of Wimpole Street (1934)");
        MOVIE_TITLES.put(943, "Cleopatra (1934)");
        MOVIE_TITLES.put(944, "Flirtation Walk (1934)");
        MOVIE_TITLES.put(945, "Here Comes the Navy (1934)");
        MOVIE_TITLES.put(946, "The House of Rothschild (1934)");
        MOVIE_TITLES.put(947, "Imitation of Life (1934)");
        MOVIE_TITLES.put(948, "The Merry Widow (1934)");
        MOVIE_TITLES.put(949, "One Night of Love (1934)");
        MOVIE_TITLES.put(950, "The Thin Man (1934)");
        MOVIE_TITLES.put(951, "Viva Villa! (1934)");
        MOVIE_TITLES.put(952, "The White Parade (1934)");
        MOVIE_TITLES.put(953, "Mutiny on the Bounty (1935)");
        MOVIE_TITLES.put(954, "Alice Adams (1935)");
        MOVIE_TITLES.put(955, "Broadway Melody of 1936 (1935)");
        MOVIE_TITLES.put(956, "Captain Blood (1935)");
        MOVIE_TITLES.put(957, "David Copperfield (1935)");
        MOVIE_TITLES.put(958, "The Informer (1935)");
        MOVIE_TITLES.put(959, "Les Misérables (1935)");
        MOVIE_TITLES.put(960, "The Lives of a Bengal Lancer (1935)");
        MOVIE_TITLES.put(961, "A Midsummer Night's Dream (1935)");
        MOVIE_TITLES.put(962, "Naughty Marietta (1935)");
        MOVIE_TITLES.put(963, "Ruggles of Red Gap (1935)");
        MOVIE_TITLES.put(964, "Top Hat (1935)");
        MOVIE_TITLES.put(965, "The Great Ziegfeld (1936)");
        MOVIE_TITLES.put(966, "Anthony Adverse (1936)");
        MOVIE_TITLES.put(967, "The Charge of the Light Brigade (1936)");
        MOVIE_TITLES.put(968, "Dodsworth (1936)");
        MOVIE_TITLES.put(969, "Libeled Lady (1936)");
        MOVIE_TITLES.put(970, "Mr. Deeds Goes to Town (1936)");
        MOVIE_TITLES.put(971, "Romeo and Juliet (1936)");
        MOVIE_TITLES.put(972, "San Francisco (1936)");
        MOVIE_TITLES.put(973, "The Story of Louis Pasteur (1936)");
        MOVIE_TITLES.put(974, "A Tale of Two Cities (1935)");
        MOVIE_TITLES.put(975, "Three Smart Girls (1936)");
        MOVIE_TITLES.put(976, "The Life of Emile Zola (1937)");
        MOVIE_TITLES.put(977, "The Awful Truth (1937)");
        MOVIE_TITLES.put(978, "Captains Courageous (1937)");
        MOVIE_TITLES.put(979, "Dead End (1937)");
        MOVIE_TITLES.put(980, "The Good Earth (1937)");
        MOVIE_TITLES.put(981, "In Old Chicago (1937)");
        MOVIE_TITLES.put(982, "Lost Horizon (1937)");
        MOVIE_TITLES.put(983, "A Star Is Born (1937)");
        MOVIE_TITLES.put(984, "Stage Door (1937)");
        MOVIE_TITLES.put(985, "Top of the Town (1937)");
        MOVIE_TITLES.put(986, "You Can't Take It with You (1938)");
        MOVIE_TITLES.put(987, "The Adventures of Robin Hood (1938)");
        MOVIE_TITLES.put(988, "Alexander's Ragtime Band (1938)");
        MOVIE_TITLES.put(989, "Boys Town (1938)");
        MOVIE_TITLES.put(990, "The Citadel (1938)");
        MOVIE_TITLES.put(991, "Four Daughters (1938)");
        MOVIE_TITLES.put(992, "Grand Illusion (1937)");
        MOVIE_TITLES.put(993, "Jezebel (1938)");
        MOVIE_TITLES.put(994, "Mad About Music (1938)");
        MOVIE_TITLES.put(995, "Marie Antoinette (1938)");
        MOVIE_TITLES.put(996, "Merrily We Live (1938)");
        MOVIE_TITLES.put(997, "Pygmalion (1938)");
        MOVIE_TITLES.put(998, "Test Pilot (1938)");
        MOVIE_TITLES.put(999, "There Goes My Heart (1938)");
        MOVIE_TITLES.put(1000, "Gone with the Wind (1939)");
        MOVIE_TITLES.put(1001, "Dark Victory (1939)");
        MOVIE_TITLES.put(1002, "Goodbye, Mr. Chips (1939)");
        MOVIE_TITLES.put(1003, "Love Affair (1939)");
        MOVIE_TITLES.put(1004, "Mr. Smith Goes to Washington (1939)");
        MOVIE_TITLES.put(1005, "Ninotchka (1939)");
        MOVIE_TITLES.put(1006, "Of Mice and Men (1939)");
        MOVIE_TITLES.put(1007, "Stagecoach (1939)");
        MOVIE_TITLES.put(1008, "The Wizard of Oz (1939)");
        MOVIE_TITLES.put(1009, "Wuthering Heights (1939)");
        MOVIE_TITLES.put(1010, "Grapes of Wrath, The (1940)");
        MOVIE_TITLES.put(1011, "All This, and Heaven Too (1940)");
        MOVIE_TITLES.put(1012, "Foreign Correspondent (1940)");
        MOVIE_TITLES.put(1013, "The Great Dictator (1940)");
        MOVIE_TITLES.put(1014, "Kitty Foyle (1940)");
        MOVIE_TITLES.put(1015, "The Letter (1940)");
        MOVIE_TITLES.put(1016, "The Long Voyage Home (1940)");
        MOVIE_TITLES.put(1017, "Our Town (1940)");
        MOVIE_TITLES.put(1018, "The Philadelphia Story (1940)");
        MOVIE_TITLES.put(1019, "Rebecca (1940)");
        MOVIE_TITLES.put(1020, "Sea Hawk, The (1940)");
        MOVIE_TITLES.put(1021, "Sergeant York (1941)");
        MOVIE_TITLES.put(1022, "Blossoms in the Dust (1941)");
        MOVIE_TITLES.put(1023, "Citizen Kane (1941)");
        MOVIE_TITLES.put(1024, "Here Comes Mr. Jordan (1941)");
        MOVIE_TITLES.put(1025, "Hold Back the Dawn (1941)");
        MOVIE_TITLES.put(1026, "How Green Was My Valley (1941)");
        MOVIE_TITLES.put(1027, "The Little Foxes (1941)");
        MOVIE_TITLES.put(1028, "The Maltese Falcon (1941)");
        MOVIE_TITLES.put(1029, "One Foot in Heaven (1941)");
        MOVIE_TITLES.put(1030, "Suspicion (1941)");
        MOVIE_TITLES.put(1031, "Wilson (1944)");
        MOVIE_TITLES.put(1032, "Since You Went Away (1944)");
        MOVIE_TITLES.put(1033, "Double Indemnity (1944)");
        MOVIE_TITLES.put(1034, "Gaslight (1944)");
        MOVIE_TITLES.put(1035, "Going My Way (1944)");
        MOVIE_TITLES.put(1036, "The Hitler Gang (1944)");
        MOVIE_TITLES.put(1037, "Laura (1944)");
        MOVIE_TITLES.put(1038, "Meet Me in St. Louis (1944)");
        MOVIE_TITLES.put(1039, "None Shall Escape (1944)");
        MOVIE_TITLES.put(1040, "The Phantom of the Opera (1943)");
        MOVIE_TITLES.put(1041, "The Song of Bernadette (1943)");
        MOVIE_TITLES.put(1042, "For Whom the Bell Tolls (1943)");
        MOVIE_TITLES.put(1043, "The Human Comedy (1943)");
        MOVIE_TITLES.put(1044, "In Which We Serve (1942)");
        MOVIE_TITLES.put(1045, "Madame Curie (1943)");
        MOVIE_TITLES.put(1046, "The More the Merrier (1943)");
        MOVIE_TITLES.put(1047, "The North Star (1943)");
        MOVIE_TITLES.put(1048, "The Ox-Bow Incident (1943)");
        MOVIE_TITLES.put(1049, "The Pride of the Yankees (1942)");
        MOVIE_TITLES.put(1050, "Random Harvest (1942)");
        MOVIE_TITLES.put(1051, "The Talk of the Town (1942)");
        MOVIE_TITLES.put(1052, "Wake Island (1942)");
        MOVIE_TITLES.put(1053, "Yankee Doodle Dandy (1942)");
        MOVIE_TITLES.put(1054, "Casablanca (1942)");
        MOVIE_TITLES.put(1055, "For Whom the Bell Tolls (1943)");
        MOVIE_TITLES.put(1056, "The Song of Bernadette (1943)");
        MOVIE_TITLES.put(1057, "Watch on the Rhine (1943)");
        MOVIE_TITLES.put(1058, "Heaven Can Wait (1943)");
        MOVIE_TITLES.put(1059, "The Human Comedy (1943)");
        MOVIE_TITLES.put(1060, "In Which We Serve (1942)");
        MOVIE_TITLES.put(1061, "Madame Curie (1943)");
        MOVIE_TITLES.put(1062, "The More the Merrier (1943)");
        MOVIE_TITLES.put(1063, "The North Star (1943)");
        MOVIE_TITLES.put(1064, "The Ox-Bow Incident (1943)");
        MOVIE_TITLES.put(1065, "The Pride of the Yankees (1942)");
        MOVIE_TITLES.put(1066, "Random Harvest (1942)");
        MOVIE_TITLES.put(1067, "The Talk of the Town (1942)");
        MOVIE_TITLES.put(1068, "Wake Island (1942)");
        MOVIE_TITLES.put(1069, "Yankee Doodle Dandy (1942)");
        MOVIE_TITLES.put(1070, "Casablanca (1942)");
        MOVIE_TITLES.put(1071, "For Whom the Bell Tolls (1943)");
        MOVIE_TITLES.put(1072, "The Song of Bernadette (1943)");
        MOVIE_TITLES.put(1073, "Watch on the Rhine (1943)");
        MOVIE_TITLES.put(1074, "Heaven Can Wait (1943)");
        MOVIE_TITLES.put(1075, "The Human Comedy (1943)");
        MOVIE_TITLES.put(1076, "In Which We Serve (1942)");
        MOVIE_TITLES.put(1077, "Madame Curie (1943)");
        MOVIE_TITLES.put(1078, "The More the Merrier (1943)");
        MOVIE_TITLES.put(1079, "The North Star (1943)");
        MOVIE_TITLES.put(1080, "The Ox-Bow Incident (1943)");
        MOVIE_TITLES.put(1081, "The Pride of the Yankees (1942)");
        MOVIE_TITLES.put(1082, "Random Harvest (1942)");
        MOVIE_TITLES.put(1083, "The Talk of the Town (1942)");
        MOVIE_TITLES.put(1084, "Wake Island (1942)");
        MOVIE_TITLES.put(1085, "Yankee Doodle Dandy (1942)");
        MOVIE_TITLES.put(1086, "Casablanca (1942)");
        MOVIE_TITLES.put(1087, "For Whom the Bell Tolls (1943)");
        MOVIE_TITLES.put(1088, "The Song of Bernadette (1943)");
        MOVIE_TITLES.put(1089, "Watch on the Rhine (1943)");
        MOVIE_TITLES.put(1090, "Heaven Can Wait (1943)");
        MOVIE_TITLES.put(1091, "The Human Comedy (1943)");
        MOVIE_TITLES.put(1092, "In Which We Serve (1942)");
        MOVIE_TITLES.put(1093, "Madame Curie (1943)");
    }

    @Autowired
    private JdbcTemplate hiveJdbcTemplate;

    public List<Recommendation> getRecommendationsByUserId(Integer userId) {
        return getRecommendationsByUserIdWithLimit(userId, Integer.MAX_VALUE);
    }

    public List<Recommendation> getRecommendationsByUserId(Integer userId, Integer page, Integer size) {
        int pageNum = (page == null || page < MIN_PAGE) ? MIN_PAGE : page;
        int pageSize = (size == null || size <= 0) ? DEFAULT_PAGE_SIZE : size;
        int offset = (pageNum - 1) * pageSize;

        logger.debug("Getting recommendations for user: {}, page: {}, size: {}, offset: {}", userId, pageNum, pageSize, offset);

        String sql = "SELECT userId, movieId, score FROM user_recommendations WHERE userId = ? ORDER BY score DESC LIMIT ? OFFSET ?";

        try {
            List<Recommendation> recommendations = hiveJdbcTemplate.query(
                    sql,
                    new Object[]{userId, pageSize, offset},
                    new RecommendationRowMapper()
            );

            for (int i = 0; i < recommendations.size(); i++) {
                recommendations.get(i).setRank(offset + i + 1);
            }

            for (Recommendation rec : recommendations) {
                enrichRecommendation(rec);
            }

            logger.debug("Found {} recommendations for user {} on page {}", recommendations.size(), userId, pageNum);
            return recommendations;

        } catch (Exception e) {
            logger.error("Error getting recommendations for user {}: {}", userId, e.getMessage(), e);
            throw new RuntimeException("Failed to get recommendations: " + e.getMessage(), e);
        }
    }

    public List<Recommendation> getRecommendationsByUserIdWithLimit(Integer userId, Integer limit) {
        logger.debug("Getting top {} recommendations for user: {}", limit, userId);

        String sql = "SELECT userId, movieId, score FROM user_recommendations WHERE userId = ? ORDER BY score DESC LIMIT ?";

        try {
            List<Recommendation> recommendations = hiveJdbcTemplate.query(
                    sql,
                    new Object[]{userId, limit},
                    new RecommendationRowMapper()
            );

            for (int i = 0; i < recommendations.size(); i++) {
                recommendations.get(i).setRank(i + 1);
            }

            for (Recommendation rec : recommendations) {
                enrichRecommendation(rec);
            }

            logger.debug("Found {} recommendations for user {}", recommendations.size(), userId);
            return recommendations;

        } catch (Exception e) {
            logger.error("Error getting recommendations for user {}: {}", userId, e.getMessage(), e);
            throw new RuntimeException("Failed to get recommendations: " + e.getMessage(), e);
        }
    }

    public int getTotalRecommendationsCount(Integer userId) {
        logger.debug("Getting total recommendations count for user: {}", userId);

        String sql = "SELECT COUNT(*) as cnt FROM user_recommendations WHERE userId = ?";

        try {
            Integer count = hiveJdbcTemplate.queryForObject(
                    sql,
                    new Object[]{userId},
                    Integer.class
            );
            return count != null ? count : 0;
        } catch (Exception e) {
            logger.error("Error getting recommendation count for user {}: {}", userId, e.getMessage(), e);
            return 0;
        }
    }

    private void enrichRecommendation(Recommendation rec) {
        if (rec == null || rec.getMovieId() == null) {
            return;
        }

        Integer movieId = rec.getMovieId();
        
        String title = MOVIE_TITLES.get(movieId);
        if (title != null) {
            rec.setTitle(title);
        } else {
            rec.setTitle("Movie " + movieId);
        }

        String genres = MOVIE_GENRES.get(movieId);
        if (genres != null) {
            rec.setGenres(genres);
        }
    }

    public List<Movie> getTopRatedMovies(Integer limit) {
        logger.debug("Getting top {} rated movies", limit);

        String sql = "SELECT movieId, avg_rating, rating_count FROM top_rated_movies LIMIT ?";

        try {
            List<Movie> movies = hiveJdbcTemplate.query(
                    sql,
                    new Object[]{limit},
                    new MovieRowMapper()
            );

            logger.debug("Found {} top rated movies", movies.size());
            return movies;

        } catch (Exception e) {
            logger.error("Error getting top rated movies: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to get top rated movies: " + e.getMessage(), e);
        }
    }

    public List<Movie> getPopularMovies(Integer limit) {
        logger.debug("Getting top {} popular movies", limit);

        String sql = "SELECT movieId, rating_count, avg_rating FROM popular_movies LIMIT ?";

        try {
            List<Movie> movies = hiveJdbcTemplate.query(
                    sql,
                    new Object[]{limit},
                    new MovieRowMapper()
            );

            logger.debug("Found {} popular movies", movies.size());
            return movies;

        } catch (Exception e) {
            logger.error("Error getting popular movies: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to get popular movies: " + e.getMessage(), e);
        }
    }

    public List<Integer> getAllUserIds() {
        logger.debug("Getting all user IDs");

        String sql = "SELECT DISTINCT userId FROM user_recommendations ORDER BY userId";

        try {
            List<Integer> userIds = hiveJdbcTemplate.query(
                    sql,
                    (rs, rowNum) -> rs.getInt("userId")
            );

            logger.debug("Found {} unique users", userIds.size());
            return userIds;

        } catch (Exception e) {
            logger.error("Error getting user IDs: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to get user IDs: " + e.getMessage(), e);
        }
    }

    public long getRecommendationCount() {
        logger.debug("Getting total recommendation count");

        String sql = "SELECT COUNT(*) as cnt FROM user_recommendations";

        try {
            Long count = hiveJdbcTemplate.queryForObject(
                    sql,
                    Long.class
            );

            logger.debug("Total recommendations: {}", count);
            return count != null ? count : 0L;

        } catch (Exception e) {
            logger.error("Error getting recommendation count: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to get recommendation count: " + e.getMessage(), e);
        }
    }

    private static class RecommendationRowMapper implements RowMapper<Recommendation> {
        @Override
        public Recommendation mapRow(ResultSet rs, int rowNum) throws SQLException {
            return Recommendation.builder()
                    .userId(rs.getInt("userId"))
                    .movieId(rs.getInt("movieId"))
                    .score(rs.getDouble("score"))
                    .rank(rowNum + 1)
                    .build();
        }
    }

    private static class MovieRowMapper implements RowMapper<Movie> {
        @Override
        public Movie mapRow(ResultSet rs, int rowNum) throws SQLException {
            Movie.MovieBuilder builder = Movie.builder()
                    .movieId(rs.getInt("movieId"));

            try {
                builder.avgRating(rs.getDouble("avg_rating"));
            } catch (SQLException e) {
                builder.avgRating(null);
            }

            try {
                builder.ratingCount(rs.getLong("rating_count"));
            } catch (SQLException e) {
                builder.ratingCount(null);
            }

            return builder.build();
        }
    }
}
