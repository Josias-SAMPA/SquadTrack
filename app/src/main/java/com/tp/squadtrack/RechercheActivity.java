package com.tp.squadtrack;

import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class RechercheActivity extends AppCompatActivity {

    private EditText etRecherche;
    private RecyclerView recyclerResultats;
    private TextView tvResultats;
    private ResultatAdapter adapter;
    private List<ResultatTMDB> listeResultats;
    private String apiKey ="6cd6e6b6d441d81a20c3b6122b820887";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recherche);

        etRecherche = findViewById(R.id.etRecherche);
        recyclerResultats = findViewById(R.id.recyclerResultats);
        tvResultats = findViewById(R.id.tvResultats);

        listeResultats = new ArrayList<>();
        adapter = new ResultatAdapter(this, listeResultats);
        recyclerResultats.setLayoutManager(new LinearLayoutManager(this));
        recyclerResultats.setAdapter(adapter);

        ImageView btnRetour = findViewById(R.id.btnRetour);
        btnRetour.setOnClickListener(v -> finish());

        etRecherche.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (keyCode == KeyEvent.KEYCODE_ENTER
                        && event.getAction() == KeyEvent.ACTION_DOWN) {
                    String query = etRecherche.getText().toString().trim();
                    if (!query.isEmpty()) {
                        rechercherSerie(query);
                    }
                    return true;
                }
                return false;
            }
        });
    }

    private void rechercherSerie(String query) {
        tvResultats.setText("Recherche en cours...");

        Executors.newSingleThreadExecutor().execute(new Runnable() {
            @Override
            public void run() {
                try {
                    // Log de la clé pour vérifier
                    android.util.Log.d("RECHERCHE_ERROR",
                            "Clé API utilisée : " + apiKey);

                    String urlStr = "https://api.themoviedb.org/3/search/tv?api_key="
                            + apiKey
                            + "&query="
                            + java.net.URLEncoder.encode(query, "UTF-8")
                            + "&language=fr-FR";

                    android.util.Log.d("RECHERCHE_ERROR", "URL : " + urlStr);

                    URL url = new URL(urlStr);
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("GET");
                    conn.setConnectTimeout(10000);
                    conn.setReadTimeout(10000);

                    int responseCode = conn.getResponseCode();
                    android.util.Log.d("RECHERCHE_ERROR",
                            "Code réponse : " + responseCode);

                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(conn.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) sb.append(line);
                    reader.close();

                    android.util.Log.d("RECHERCHE_ERROR",
                            "Réponse JSON : " + sb.toString().substring(0, 100));

                    // Parsing JSON
                    JSONObject json = new JSONObject(sb.toString());
                    JSONArray results = json.getJSONArray("results");

                    listeResultats.clear();
                    for (int i = 0; i < results.length(); i++) {
                        JSONObject item = results.getJSONObject(i);
                        String titre = item.optString("name", "Inconnu");
                        String date = item.optString("first_air_date", "");
                        String annee = date.length() >= 4
                                ? date.substring(0, 4) : "?";
                        double note = item.optDouble("vote_average", 0);
                        String affiche = item.optString("poster_path", "");
                        // synopsis ajouté ici
                        String synopsis = item.optString("overview",
                                "Synopsis non disponible.");
                        int id = item.optInt("id", 0);

                        // 6 paramètres avec synopsis
                        listeResultats.add(new ResultatTMDB(
                                id, titre, annee, note, affiche, synopsis));
                    }

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            adapter.notifyDataSetChanged();
                            tvResultats.setText("Résultats pour \""
                                    + query + "\"");
                            if (listeResultats.isEmpty()) {
                                Toast.makeText(RechercheActivity.this,
                                        "Aucun résultat trouvé",
                                        Toast.LENGTH_SHORT).show();
                            }
                        }
                    });

                } catch (Exception e) {
                    // Log erreur exacte
                    android.util.Log.e("RECHERCHE_ERROR",
                            "Erreur : " + e.getMessage());
                    android.util.Log.e("RECHERCHE_ERROR",
                            "Type : " + e.getClass().getName());

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            tvResultats.setText("Erreur : " + e.getMessage());
                            Toast.makeText(RechercheActivity.this,
                                    "Erreur : " + e.getMessage(),
                                    Toast.LENGTH_LONG).show();
                        }
                    });
                }
            }
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (etRecherche != null) {
            outState.putString("query", etRecherche.getText().toString());
        }
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        String query = savedInstanceState.getString("query", "");
        if (!query.isEmpty()) {
            etRecherche.setText(query);
            rechercherSerie(query);
        }
    }
}