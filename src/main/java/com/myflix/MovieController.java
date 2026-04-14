package com.myflix;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
public class MovieController {

    @Autowired
    private MovieService movieService;

    @GetMapping("/")
    public String index(
            @RequestParam(name = "genre", required = false) String genre,
            @RequestParam(name = "sort_by", required = false) String sortBy,
            @RequestParam(name = "region", required = false) String region,
            @RequestParam(name = "year", required = false) String year,
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "page", defaultValue = "1") int page,
            HttpSession session,
            Model model) {

        // --- 1. LOGIKA TAHUN OTOMATIS ---
        // Mengambil tahun sekarang (2026) secara dinamis agar dropdown selalu update
        int currentYear = LocalDate.now().getYear(); 
        List<Integer> years = new ArrayList<>();
        // Loop dari tahun sekarang mundur sampai tahun 2000
        for (int i = currentYear; i >= 2000; i--) {
            years.add(i);
        }
        model.addAttribute("yearsList", years);

        // --- 2. VALIDASI PARAMETER ---
        // Mengubah string kosong dari URL menjadi null agar tidak merusak filter API TMDB
        if (genre != null && genre.isEmpty()) genre = null;
        if (sortBy != null && sortBy.isEmpty()) sortBy = null;
        if (region != null && region.isEmpty()) region = null;
        if (year != null && year.isEmpty()) year = null;
        if (search != null && search.isEmpty()) search = null;

        // --- 3. AMBIL DATA DARI SERVICE ---
        Map<String, Object> data;
        if (search != null) {
            data = movieService.searchMovies(search, page);
        } else if (genre != null || sortBy != null || region != null || year != null) {
            // Pastikan MovieService.java kamu sudah menggunakan 'with_origin_country' untuk region
            data = movieService.getFilteredMovies(genre, sortBy, region, year, page);
        } else {
            data = movieService.getTrendingMovies(page);
        }

        // --- 4. KELOLA PAGINATION ---
        int totalPages = 1;
        if (data != null && data.get("total_pages") != null) {
            totalPages = (int) data.get("total_pages");
            // Batasi maksimal 500 halaman sesuai aturan API TMDB
            if (totalPages > 500) totalPages = 500;
        }

        // --- 5. SET PROFILE SESSION ---
        if (session.getAttribute("profileName") == null) session.setAttribute("profileName", "sinchann");
        if (session.getAttribute("avatarUrl") == null) session.setAttribute("avatarUrl", "https://i.pravatar.cc/150?u=myflix");

        // --- 6. KIRIM DATA KE TEMPLATE (HTML) ---
        model.addAttribute("movies", data != null ? data.get("results") : null);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("selectedGenre", genre);
        model.addAttribute("selectedSort", sortBy);
        model.addAttribute("selectedRegion", region);
        model.addAttribute("selectedYear", year);
        model.addAttribute("selectedSearch", search);

        return "index";
    }

    @GetMapping("/movie/{id}")
    public String getMovieDetail(@PathVariable("id") String id, Model model) {
        try {
            Map<String, Object> movie = movieService.getMovieDetails(id);
            if (movie != null) {
                model.addAttribute("m", movie);
                if (movie.get("recommendations") != null) {
                    Map<String, Object> recommendations = (Map<String, Object>) movie.get("recommendations");
                    model.addAttribute("relatedMovies", recommendations.get("results"));
                }
                return "detail";
            } else {
                return "redirect:/";
            }
        } catch (Exception e) {
            return "redirect:/";
        }
    }

    @GetMapping("/watchlist")
    public String showWatchlist() {
        return "watchlist";
    }

    @GetMapping("/settings")
    public String showSettings(HttpSession session, Model model) {
        model.addAttribute("profileName", session.getAttribute("profileName") != null ? session.getAttribute("profileName") : "sinchann");
        model.addAttribute("avatarUrl", session.getAttribute("avatarUrl") != null ? session.getAttribute("avatarUrl") : "https://i.pravatar.cc/150?u=myflix");
        model.addAttribute("theme", "Cyberpunk Neon (Default)");
        return "settings";
    }

    @PostMapping("/settings/update")
    @ResponseBody
    public String updateSettings(
            @RequestParam(value = "profileName", required = false) String profileName,
            @RequestParam(value = "avatarUrl", required = false) String avatarUrl,
            HttpSession session) {

        if (profileName != null && !profileName.isEmpty()) {
            session.setAttribute("profileName", profileName);
        }
        if (avatarUrl != null && !avatarUrl.isEmpty()) {
            session.setAttribute("avatarUrl", avatarUrl);
        }
        return "Success";
    }
}