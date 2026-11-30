package com.kelompok8.frontend.network;

public class ScoreEntry {
    private String scoreId;
    private String playerName;
    private double completionTime;
    private double remainingHp;
    private String createdAt;

    public ScoreEntry() {}

    public String getScoreId() {
        return scoreId;
    }

    public String getPlayerName() {
        return playerName;
    }

    public double getCompletionTime() {
        return completionTime;
    }

    public double getRemainingHp() {
        return remainingHp;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
