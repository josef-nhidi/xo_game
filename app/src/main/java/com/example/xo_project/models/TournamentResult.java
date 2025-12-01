package com.example.xo_project.models;

import java.io.Serializable;

/**
 * Data class to store tournament results
 * Implements Serializable for file storage
 */
public class TournamentResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private int playerXScore;      // Number of games won by player X
    private int playerOScore;      // Number of games won by player O
    private int drawCount;         // Number of draw games
    private int totalGames;        // Total number of games played
    private String winner;         // Tournament winner: "X", "O", or "Égalité"

    // Constructor
    public TournamentResult(int playerXScore, int playerOScore, int drawCount,
                            int totalGames, String winner) {
        this.playerXScore = playerXScore;
        this.playerOScore = playerOScore;
        this.drawCount = drawCount;
        this.totalGames = totalGames;
        this.winner = winner;
    }

    // Getters
    public int getPlayerXScore() {
        return playerXScore;
    }

    public int getPlayerOScore() {
        return playerOScore;
    }

    public int getDrawCount() {
        return drawCount;
    }

    public int getTotalGames() {
        return totalGames;
    }

    public String getWinner() {
        return winner;
    }

    // Setters (if needed)
    public void setPlayerXScore(int playerXScore) {
        this.playerXScore = playerXScore;
    }

    public void setPlayerOScore(int playerOScore) {
        this.playerOScore = playerOScore;
    }

    public void setDrawCount(int drawCount) {
        this.drawCount = drawCount;
    }

    public void setTotalGames(int totalGames) {
        this.totalGames = totalGames;
    }

    public void setWinner(String winner) {
        this.winner = winner;
    }
}