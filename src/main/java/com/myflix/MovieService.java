package com.myflix;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import java.util.Map;

@Service
public class MovieService {

    // API Key TMDB milikmu
    private final String API_KEY = "d56da0e5b5071e289937d3d2554b1480";
    private final String BASE_URL = "https://api.themoviedb.org/3";
    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Mengambil film yang sedang trending (Halaman depan)
     */
    public Map<String, Object> getTrendingMovies(int page) {
        String url = UriComponentsBuilder.fromHttpUrl(BASE_URL + "/trending/movie/week")
                .queryParam("api_key", API_KEY)
                .queryParam("page", page)
                .toUriString();
        return restTemplate.getForObject(url, Map.class);
    }

    /**
     * Mencari film berdasarkan kata kunci (Search Bar)
     */
    public Map<String, Object> searchMovies(String query, int page) {
        String url = UriComponentsBuilder.fromHttpUrl(BASE_URL + "/search/movie")
                .queryParam("api_key", API_KEY)
                .queryParam("query", query)
                .queryParam("page", page)
                .toUriString();
        return restTemplate.getForObject(url, Map.class);
    }

    /**
     * Mengambil film berdasarkan filter (Genre, Sort, Negara, Tahun)
     * PERBAIKAN: Menggunakan with_origin_country untuk filter negara
     */
    public Map<String, Object> getFilteredMovies(String genre, String sortBy, String region, String year, int page) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(BASE_URL + "/discover/movie")
                .queryParam("api_key", API_KEY)
                .queryParam("page", page);

        if (genre != null) builder.queryParam("with_genres", genre);
        if (sortBy != null) builder.queryParam("sort_by", sortBy);
        
        // Perubahan di sini: region diubah menjadi with_origin_country agar filter negara akurat
        if (region != null) builder.queryParam("with_origin_country", region); 
        
        if (year != null) builder.queryParam("primary_release_year", year);

        return restTemplate.getForObject(builder.toUriString(), Map.class);
    }

    /**
     * Mengambil detail film beserta rekomendasi (Untuk detail.html)
     */
    public Map<String, Object> getMovieDetails(String id) {
        String url = UriComponentsBuilder.fromHttpUrl(BASE_URL + "/movie/" + id)
                .queryParam("api_key", API_KEY)
                .queryParam("append_to_response", "recommendations,videos")
                .toUriString();
        return restTemplate.getForObject(url, Map.class);
    }
}