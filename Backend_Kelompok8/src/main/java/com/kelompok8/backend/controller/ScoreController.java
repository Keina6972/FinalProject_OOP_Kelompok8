package com.kelompok8.backend.controller;

import com.kelompok8.backend.model.Score;
import com.kelompok8.backend.model.User;
import com.kelompok8.backend.service.AuthService;
import com.kelompok8.backend.service.ScoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/scores")
public class ScoreController {
    @Autowired
    private ScoreService scoreService;

    @Autowired
    private AuthService authService;

    @GetMapping
    public ResponseEntity<List<Score>> getAllScores() {
        return ResponseEntity.ok(scoreService.getAllScores());
    }

    @GetMapping("/leaderboard")
    public ResponseEntity<List<Score>> getLeaderboard(@RequestParam(defaultValue = "10") Integer limit) {
        return ResponseEntity.ok(scoreService.getLeaderboard(limit));
    }

    @PostMapping
    public ResponseEntity<?> createScore(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody(required = false) Score score) {
        try {
            User currentUser = authService.requireUserByAuthHeader(authHeader);
            Score created = scoreService.createScore(score, currentUser);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (SecurityException e) {
            String message = e.getMessage() != null ? e.getMessage() : "Invalid or missing auth token";
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", message));
        } catch (IllegalArgumentException e) {
            String message = e.getMessage() != null ? e.getMessage() : "Invalid score request";
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", message));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteScore(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable UUID id) {
        try {
            User currentUser = authService.requireUserByAuthHeader(authHeader);
            scoreService.deleteScore(id, currentUser);
            return ResponseEntity.ok(Map.of("message", "Score deleted successfully"));
        } catch (SecurityException e) {
            String message = e.getMessage() != null ? e.getMessage() : "Invalid or missing auth token";
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", message));
        } catch (IllegalStateException e) {
            String message = e.getMessage() != null ? e.getMessage() : "Forbidden";
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("error", message));
        } catch (NoSuchElementException e) {
            String message = e.getMessage() != null ? e.getMessage() : "Score not found";
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", message));
        }
    }
}
