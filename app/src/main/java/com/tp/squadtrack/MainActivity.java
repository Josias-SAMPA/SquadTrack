package com.tp.squadtrack;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FilmAdapter adapter;
    private List<Film> listeFilms;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize RecyclerView
        recyclerView = findViewById(R.id.recyclerCollection);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Empty list at start — filled in onResume
        listeFilms = new ArrayList<>();
        adapter = new FilmAdapter(this, listeFilms);
        recyclerView.setAdapter(adapter);

        // Button + → opens RechercheActivity
        FloatingActionButton btnAjouter = findViewById(R.id.btnAjouter);
        btnAjouter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, RechercheActivity.class);
                startActivity(intent);
            }
        });

        // Settings button → opens ParametresActivity
        ImageView btnSettings = findViewById(R.id.btnSettings);
        btnSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, ParametresActivity.class);
                startActivity(intent);
            }
        });
    }

    // Called every time the screen comes back into focus
    // We reload the collection here so any newly added film appears immediately
    @Override
    protected void onResume() {
        super.onResume();
        listeFilms.clear();
        listeFilms.addAll(loadCollectionFromFile());
        adapter.notifyDataSetChanged();
    }

    // Called when the activity is no longer visible
    // No saving needed here — saving is handled in DetailActivity
    @Override
    protected void onPause() {
        super.onPause();
    }

    // Called when the activity is destroyed
    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

    // Save current state in case of screen rotation
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("nbFilms", listeFilms.size());
    }

    // Restore state after screen rotation
    // The list will be reloaded automatically by onResume
    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
    }

    // Read collection.json and return the list of saved films
    private List<Film> loadCollectionFromFile() {
        List<Film> collection = new ArrayList<>();
        try {
            FileInputStream fis = openFileInput("collection.json");
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(fis));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            fis.close();

            JSONArray array = new JSONArray(sb.toString());
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                Film f = new Film(
                        obj.optString("titre", ""),
                        obj.optString("statut", "À voir"),
                        (float) obj.optDouble("note", 0),
                        obj.optString("cheminAffiche", ""),
                        obj.optString("synopsis", "")
                );
                collection.add(f);
            }

        } catch (FileNotFoundException e) {
            // File not yet created — first launch, normal behavior
        } catch (Exception e) {
            e.printStackTrace();
        }
        return collection;
    }
}