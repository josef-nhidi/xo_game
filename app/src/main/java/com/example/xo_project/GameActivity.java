package com.example.xo_project;

import android.content.DialogInterface;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.xo_project.models.TournamentResult;

import java.io.FileOutputStream;
import java.io.ObjectOutputStream;

public class GameActivity extends AppCompatActivity {

    private TextView tvGameNumber;
    private TextView tvScoreX;
    private TextView tvScoreO;
    private TextView tvDraws;
    private Button[][] gridButtons;
    private WinningLineView winningLineView;

    private static final String TOURNAMENT_FILE = "tournament_data.ser";

    // Game board (0 = empty, 1 = X, 2 = O)
    private int[][] board;

    // Game state
    private int currentPlayer = 1; // 1 = X, 2 = O
    private String playerSymbol = "X"; // Symbol chosen by user
    private int totalGames = 5;
    private int currentGameNumber = 1;
    private int scoreX = 0;
    private int scoreO = 0;
    private int drawCount = 0;
    private int movesCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        // Get intent data
        playerSymbol = getIntent().getStringExtra("PLAYER_SYMBOL");
        if (playerSymbol == null) playerSymbol = "X";
        totalGames = getIntent().getIntExtra("TOTAL_GAMES", 5);

        initializeViews();
        initializeBoard();
        updateScoreDisplay();
        updateGameNumber();
    }

    /**
     * Initialize all UI components including the 3x3 grid
     */
    private void initializeViews() {
        tvGameNumber = findViewById(R.id.tvGameNumber);
        tvScoreX = findViewById(R.id.tvScoreX);
        tvScoreO = findViewById(R.id.tvScoreO);
        tvDraws = findViewById(R.id.tvDraws);
        winningLineView = findViewById(R.id.winningLineView);

        // Initialize grid buttons
        gridButtons = new Button[3][3];
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                String buttonID = "btn_" + row + "_" + col;
                int resID = getResources().getIdentifier(buttonID, "id", getPackageName());
                gridButtons[row][col] = findViewById(resID);

                final int finalRow = row;
                final int finalCol = col;
                gridButtons[row][col].setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        onCellClicked(finalRow, finalCol);
                    }
                });
            }
        }
    }

    /**
     * Initialize the game board
     */
    private void initializeBoard() {
        board = new int[3][3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                board[i][j] = 0;
            }
        }
    }

    /**
     * Handle cell click on the game board
     */
    private void onCellClicked(int row, int col) {
        // Check if cell is already occupied
        if (board[row][col] != 0) {
            Toast.makeText(this, "Case déjà occupée!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Place symbol
        board[row][col] = currentPlayer;
        gridButtons[row][col].setText(currentPlayer == 1 ? "X" : "O");
        gridButtons[row][col].setEnabled(false);
        movesCount++;

        // Check for winner
        if (checkWinner()) {
            handleGameEnd(currentPlayer);
            return;
        }

        // Check for draw
        if (movesCount == 9) {
            handleGameEnd(0); // 0 = draw
            return;
        }

        // Switch player
        currentPlayer = (currentPlayer == 1) ? 2 : 1;
    }

    /**
     * Check if current player has won
     */
    private boolean checkWinner() {
        int player = currentPlayer;

        // Check rows
        for (int row = 0; row < 3; row++) {
            if (board[row][0] == player && board[row][1] == player && board[row][2] == player) {
                winningLineView.drawWinningLine(row, 0, row, 2);
                return true;
            }
        }

        // Check columns
        for (int col = 0; col < 3; col++) {
            if (board[0][col] == player && board[1][col] == player && board[2][col] == player) {
                winningLineView.drawWinningLine(0, col, 2, col);
                return true;
            }
        }

        // Check diagonals
        if (board[0][0] == player && board[1][1] == player && board[2][2] == player) {
            winningLineView.drawWinningLine(0, 0, 2, 2);
            return true;
        }
        if (board[0][2] == player && board[1][1] == player && board[2][0] == player) {
            winningLineView.drawWinningLine(0, 2, 2, 0);
            return true;
        }

        return false;
    }

    /**
     * Handle end of current game
     * @param winner: 0 = draw, 1 = X, 2 = O
     */
    private void handleGameEnd(int winner) {
        // Disable all buttons to prevent further clicks
        disableAllButtons();

        // Update scores
        switch (winner) {
            case 0:
                drawCount++;
                Toast.makeText(this, "Partie nulle!", Toast.LENGTH_SHORT).show();
                break;
            case 1:
                scoreX++;
                Toast.makeText(this, "Joueur X gagne!", Toast.LENGTH_SHORT).show();
                break;
            case 2:
                scoreO++;
                Toast.makeText(this, "Joueur O gagne!", Toast.LENGTH_SHORT).show();
                break;
        }

        updateScoreDisplay();

        // Check if tournament is finished
        if (currentGameNumber >= totalGames) {
            // Delay before showing results
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    showTournamentResults();
                }
            }, 1500);
        } else {
            // Move to next game after a short delay
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    startNextGame();
                }
            }, 1500);
        }
    }

    /**
     * Disable all grid buttons (called when game ends)
     */
    private void disableAllButtons() {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                gridButtons[row][col].setEnabled(false);
            }
        }
    }

    /**
     * Start the next game in the tournament
     */
    private void startNextGame() {
        currentGameNumber++;
        resetBoard();
        updateGameNumber();
        updateScoreDisplay();
    }

    /**
     * Reset the game board for a new game
     */
    private void resetBoard() {
        initializeBoard();
        movesCount = 0;
        currentPlayer = 1;
        winningLineView.clear();

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                gridButtons[row][col].setText("");
                gridButtons[row][col].setEnabled(true);
            }
        }
    }

    /**
     * Update game number display
     */
    private void updateGameNumber() {
        tvGameNumber.setText("Partie " + currentGameNumber + " / " + totalGames);
    }

    /**
     * Update score display
     */
    private void updateScoreDisplay() {
        tvScoreX.setText(String.valueOf(scoreX));
        tvScoreO.setText(String.valueOf(scoreO));
        tvDraws.setText(String.valueOf(drawCount));
    }

    /**
     * Show tournament results and save option
     */
    private void showTournamentResults() {
        String winner;
        if (scoreX > scoreO) {
            winner = "Victoire du joueur X";
        } else if (scoreO > scoreX) {
            winner = "Victoire du joueur O";
        } else {
            winner = "Égalité";
        }

        String message = "Score final:\n" +
                "Joueur X: " + scoreX + "\n" +
                "Joueur O: " + scoreO + "\n" +
                "Parties nulles: " + drawCount + "\n\n" +
                winner;

        new AlertDialog.Builder(this)
                .setTitle("Résultat du tournoi")
                .setMessage(message)
                .setCancelable(false)
                .setPositiveButton("Sauvegarder le tournoi", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        saveTournament();
                    }
                })
                .setNegativeButton("Revenir à l'accueil", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        finish();
                    }
                })
                .show();
    }

    /**
     * Save tournament results to internal file using serialization
     */
    private void saveTournament() {
        String winnerName;
        if (scoreX > scoreO) {
            winnerName = "X";
        } else if (scoreO > scoreX) {
            winnerName = "O";
        } else {
            winnerName = "Égalité";
        }

        TournamentResult tournament = new TournamentResult(
                scoreX,
                scoreO,
                drawCount,
                totalGames,
                winnerName
        );

        try {
            FileOutputStream fileOutputStream = openFileOutput(TOURNAMENT_FILE, MODE_PRIVATE);
            ObjectOutputStream objectOutputStream = new ObjectOutputStream(fileOutputStream);
            objectOutputStream.writeObject(tournament);
            objectOutputStream.close();
            fileOutputStream.close();

            Toast.makeText(this, "Tournoi sauvegardé!", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Erreur lors de la sauvegarde", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }

        finish();
    }
}
