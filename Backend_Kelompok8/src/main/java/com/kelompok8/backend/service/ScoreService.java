package com.kelompok8.backend.service;

import com.kelompok8.backend.model.Score;
import com.kelompok8.backend.model.User;
import com.kelompok8.backend.repository.ScoreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class ScoreService {
    @Autowired
    private ScoreRepository scoreRepository;

    public Score createScore(Score score, User currentUser) {
        if (score == null) {
            throw new IllegalArgumentException("Score request body is required");
        }
        if (score.getCompletionTime() == null || score.getCompletionTime() <= 0) {
            throw new IllegalArgumentException("Completion time must be greater than 0");
        }
        if (score.getRemainingHp() == null || score.getRemainingHp() < 0) {
            throw new IllegalArgumentException("Remaining HP cannot be negative");
        }
        score.setScoreId(null);
        score.setUser(currentUser);
        score.setPlayerName(currentUser.getUsername());
        return scoreRepository.save(score);
    }

    public List<Score> getAllScores() {
        return scoreRepository.findAll();
    }

    public List<Score> getLeaderboard() {
        return scoreRepository.findAllByOrderByCompletionTimeDescRemainingHpDesc();
    }

    public List<Score> getLeaderboard(Integer limit) {
        int safeLimit = (limit == null || limit < 1) ? 10 : Math.min(limit, 100);
        return scoreRepository.findTopScores(PageRequest.of(0, safeLimit));
    }

    public void deleteScore(UUID id, User currentUser) {
        Score score = scoreRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Score not found with id: " + id));
        if (score.getUser() == null || !score.getUser().getUserId().equals(currentUser.getUserId())) {
            throw new IllegalStateException("You can only delete your own score");
        }
        scoreRepository.delete(score);
    }
}
