package com.example.xo_project;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.xo_project.models.TournamentResult;

import java.io.FileInputStream;
import java.io.ObjectInputStream;

public class MainActivity extends AppCompatActivity {

    private Button btnPlay;
    private Button btnPrinciple;
    private Button btnLoadTournament;
    private RadioGroup radioGroupSymbol;
    private RadioButton radioX;
    private RadioButton radioO;
    private Spinner spinnerGames;

    private static final String TOURNAMENT_FILE = "tournament_data.ser";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeViews();
        setupSpinner();
        setupListeners();
    }

    /**
     * Initialize all UI components
     */
    private void initializeViews() {
        btnPlay = findViewById(R.id.btnPlay);
        btnPrinciple = findViewById(R.id.btnPrinciple);
        btnLoadTournament = findViewById(R.id.btnLoadTournament);
        radioGroupSymbol = findViewById(R.id.radioGroupSymbol);
        radioX = findViewById(R.id.radioX);
        radioO = findViewById(R.id.radioO);
        spinnerGames = findViewById(R.id.spinnerGames);

        // Set X as default selection
        radioX.setChecked(true);
    }

    /**
     * Setup spinner with game count options (5, 10, 15)
     */
    private void setupSpinner() {
        String[] gameOptions = {"5 parties", "10 parties", "15 parties"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                gameOptions
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGames.setAdapter(adapter);
    }

    /**
     * Setup button click listeners
     */
    private void setupListeners() {
        btnPlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startGame();
            }
        });

        btnPrinciple.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showGamePrinciple();
            }
        });

        btnLoadTournament.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadLastTournament();
            }
        });
    }

    /**
     * Start the game with selected parameters
     */
    private void startGame() {
        String selectedSymbol = radioX.isChecked() ? "X" : "O";

        int totalGames;
        switch (spinnerGames.getSelectedItemPosition()) {
            case 0:
                totalGames = 5;
                break;
            case 1:
                totalGames = 10;
                break;
            case 2:
                totalGames = 15;
                break;
            default:
                totalGames = 5;
        }

        Intent intent = new Intent(MainActivity.this, GameActivity.class);
        intent.putExtra("PLAYER_SYMBOL", selectedSymbol);
        intent.putExtra("TOTAL_GAMES", totalGames);
        startActivity(intent);
    }

    /**
     * Show game principle dialog
     */
    private void showGamePrinciple() {
        String principle = "Principe du jeu X-O\n\n" +
                "Le jeu X-O se joue sur une grille de 3×3 cases.\n\n" +
                "Règles:\n" +
                "• Deux joueurs s'affrontent: X et O\n" +
                "• À tour de rôle, chaque joueur place son symbole\n" +
                "• Victoire: aligner 3 symboles identiques (ligne, colonne ou diagonale)\n" +
                "• Partie nulle: toutes les cases remplies sans vainqueur\n\n" +
                "Tournoi:\n" +
                "• Plusieurs parties se succèdent\n" +
                "• Les scores sont cumulés automatiquement\n" +
                "• Le vainqueur du tournoi est celui avec le plus de victoires";

        new AlertDialog.Builder(this)
                .setTitle("Principe du jeu")
                .setMessage(principle)
                .setPositiveButton("OK", null)
                .show();
    }

    /**
     * Load and display last tournament results from file
     */
    private void loadLastTournament() {
        try {
            FileInputStream fileInputStream = openFileInput(TOURNAMENT_FILE);
            ObjectInputStream objectInputStream = new ObjectInputStream(fileInputStream);
            TournamentResult tournament = (TournamentResult) objectInputStream.readObject();
            objectInputStream.close();
            fileInputStream.close();

            displayTournamentResults(tournament);
        } catch (Exception e) {
            Toast.makeText(this, "Aucun tournoi sauvegardé", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Display tournament results in a dialog
     */
    private void displayTournamentResults(TournamentResult tournament) {
        String results = "Score du joueur X: " + tournament.getPlayerXScore() + "\n" +
                "Score du joueur O: " + tournament.getPlayerOScore() + "\n" +
                "Parties nulles: " + tournament.getDrawCount() + "\n" +
                "Total de parties: " + tournament.getTotalGames() + "\n\n" +
                "Vainqueur du tournoi: " + tournament.getWinner();

        new AlertDialog.Builder(this)
                .setTitle("Dernier tournoi")
                .setMessage(results)
                .setPositiveButton("OK", null)
                .show();
    }
}