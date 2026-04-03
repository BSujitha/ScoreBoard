package com.example.scoreboard;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private EditText editName, editScore;
    private TextView textViewId;
    private Button btnSave, btnUpdate, btnDelete, btnClear;
    private ListView listViewPlayers;

    private PlayerDBHelper dbHelper;
    private ArrayAdapter<Player> listAdapter;
    private List<Player> playerList;

    private int selectedPlayerId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Bind views
        editName = findViewById(R.id.editName);
        editScore = findViewById(R.id.editScore);
        textViewId = findViewById(R.id.textViewId);
        btnSave = findViewById(R.id.btnSave);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
        btnClear = findViewById(R.id.btnClear);
        listViewPlayers = findViewById(R.id.listViewPlayers);

        // Initialize DB helper
        dbHelper = new PlayerDBHelper(this);

        // Initialize list
        playerList = dbHelper.getAllPlayersSortedByScore();
        Log.d("Scoreboard", "Initial player list size: " + playerList.size());

        listAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_2,
                android.R.id.text1,
                playerList) {
            @Override
            public View getView(int position, View convertView, android.view.ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView text1 = view.findViewById(android.R.id.text1);
                TextView text2 = view.findViewById(android.R.id.text2);
                Player p = playerList.get(position);
                text1.setText(p.getName());
                text2.setText("Score: " + p.getScore());
                return view;
            }
        };
        listViewPlayers.setAdapter(listAdapter);

        // List click: select player for edit/delete
        listViewPlayers.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Player p = playerList.get(position);
                setSelectedPlayer(p);
            }
        });

        // Buttons
        btnSave.setOnClickListener(v -> handleSave());
        btnUpdate.setOnClickListener(v -> handleUpdate());
        btnDelete.setOnClickListener(v -> handleDelete());
        btnClear.setOnClickListener(v -> clearForm());

        setupButtons();
    }

    private void setSelectedPlayer(Player p) {
        selectedPlayerId = p.getId();
        editName.setText(p.getName());
        editScore.setText(String.valueOf(p.getScore()));
        textViewId.setText("Edit player #" + p.getId());
        setupButtons();
    }

    private void clearForm() {
        editName.setText("");
        editScore.setText("");
        textViewId.setText("Add new player");
        selectedPlayerId = -1;
        setupButtons();
    }

    private void setupButtons() {
        btnSave.setEnabled(selectedPlayerId == -1);
        btnUpdate.setEnabled(selectedPlayerId != -1);
        btnDelete.setEnabled(selectedPlayerId != -1);
    }

    private void handleSave() {
        String name = editName.getText().toString().trim();
        String scoreStr = editScore.getText().toString().trim();

        if (name.isEmpty()) {
            Toast.makeText(this, "Name is required", Toast.LENGTH_SHORT).show();
            return;
        }

        if (scoreStr.isEmpty()) {
            Toast.makeText(this, "Score is required", Toast.LENGTH_SHORT).show();
            return;
        }

        int score;
        try {
            score = Integer.parseInt(scoreStr);
        } catch (Exception e) {
            Toast.makeText(this, "Invalid score", Toast.LENGTH_SHORT).show();
            return;
        }

        Player p = new Player(name, score);
        long rowId = dbHelper.addPlayer(p);

        if (rowId != -1) {
            Toast.makeText(this, "Player added", Toast.LENGTH_SHORT).show();
            reloadList();
            clearForm();
        } else {
            Toast.makeText(this, "Error adding player", Toast.LENGTH_SHORT).show();
        }
    }

    private void handleUpdate() {
        if (selectedPlayerId == -1) return;

        String name = editName.getText().toString().trim();
        String scoreStr = editScore.getText().toString().trim();

        if (name.isEmpty()) {
            Toast.makeText(this, "Name is required", Toast.LENGTH_SHORT).show();
            return;
        }

        if (scoreStr.isEmpty()) {
            Toast.makeText(this, "Score is required", Toast.LENGTH_SHORT).show();
            return;
        }

        int score;
        try {
            score = Integer.parseInt(scoreStr);
        } catch (Exception e) {
            Toast.makeText(this, "Invalid score", Toast.LENGTH_SHORT).show();
            return;
        }

        Player p = new Player(selectedPlayerId, name, score);
        boolean success = dbHelper.updatePlayer(p);

        if (success) {
            Toast.makeText(this, "Player updated", Toast.LENGTH_SHORT).show();
            reloadList();
            clearForm();
        } else {
            Toast.makeText(this, "Error updating player", Toast.LENGTH_SHORT).show();
        }
    }

    private void handleDelete() {
        if (selectedPlayerId == -1) return;

        boolean success = dbHelper.deletePlayer(selectedPlayerId);

        if (success) {
            Toast.makeText(this, "Player deleted", Toast.LENGTH_SHORT).show();
            reloadList();
            clearForm();
        } else {
            Toast.makeText(this, "Error deleting player", Toast.LENGTH_SHORT).show();
        }
    }

    private void reloadList() {
        Log.d("Scoreboard", "Reloading list from DB...");
        playerList.clear();
        playerList.addAll(dbHelper.getAllPlayersSortedByScore());
        Log.d("Scoreboard", "Reloaded list size: " + playerList.size());
        listAdapter.notifyDataSetChanged();
    }
}