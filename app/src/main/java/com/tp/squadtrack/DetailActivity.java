package com.tp.squadtrack;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class DetailActivity extends AppCompatActivity {

    private TextView tvTitre, tvAnnee, tvNote, tvSynopsis, tvDateChoisie;
    private Spinner spinnerStatut;
    private RatingBar ratingBar;
    private EditText etAvis;
    private Button btnDatePicker, btnArchiver;
    private String cheminAffiche = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        // Initialisation des vues
        tvTitre       = findViewById(R.id.tvTitreDetail);
        tvAnnee       = findViewById(R.id.tvAnneeDetail);
        tvNote        = findViewById(R.id.tvNoteTMDB);
        tvSynopsis    = findViewById(R.id.tvSynopsis);
        tvDateChoisie = findViewById(R.id.tvDateChoisie);
        spinnerStatut = findViewById(R.id.spinnerStatut);
        ratingBar     = findViewById(R.id.ratingBarDetail);
        etAvis        = findViewById(R.id.etAvis);
        btnDatePicker = findViewById(R.id.btnDatePicker);
        btnArchiver   = findViewById(R.id.btnArchiver);

        // Récupération des données depuis RechercheActivity
        String titre   = getIntent().getStringExtra("titre");
        String annee   = getIntent().getStringExtra("annee");
        double note    = getIntent().getDoubleExtra("note", 0);
        String synopsis = getIntent().getStringExtra("synopsis");
        cheminAffiche  = getIntent().getStringExtra("cheminAffiche") != null
                ? getIntent().getStringExtra("cheminAffiche") : "";

        // Affichage des données TMDB
        tvTitre.setText(titre);
        tvAnnee.setText("Policier · " + annee);
        tvNote.setText("⭐ " + note + " TMDB");
        tvSynopsis.setText(synopsis != null ? synopsis : "Synopsis non disponible.");

        // Spinner statut
        String[] statuts = {"À voir", "En cours", "Vu"};
        ArrayAdapter<String> adapterSpinner = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                statuts);
        adapterSpinner.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        spinnerStatut.setAdapter(adapterSpinner);

        // Bouton retour
        ImageView btnRetour = findViewById(R.id.btnRetour);
        btnRetour.setOnClickListener(v -> finish());

        // DatePicker
        btnDatePicker.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(this,
                    (view, year1, month, day) -> {
                        String date = day + "/" + (month + 1) + "/" + year1;
                        tvDateChoisie.setText("Date : " + date);
                    },
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH)
            ).show();
        });

        // Bouton Archiver
        String titreFinal = titre;
        String synopsisFinal = synopsis;
        btnArchiver.setOnClickListener(v -> {
            float maNote = ratingBar.getRating();

            if (maNote == 0) {
                Toast.makeText(this,
                        "Donne une note avant d'archiver !",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            String statut = spinnerStatut.getSelectedItem().toString();
            String avis   = etAvis.getText().toString();
            String date   = tvDateChoisie.getText().toString();

            // Créer le film avec toutes les infos
            Film film = new Film(
                    titreFinal,
                    statut,
                    maNote,
                    cheminAffiche,
                    synopsisFinal != null ? synopsisFinal : ""
            );

            // ← SAUVEGARDER DANS LE FICHIER
            try {
                sauvegarderFilm(film);
                Toast.makeText(this,
                        titreFinal + " ajouté à ta collection !",
                        Toast.LENGTH_SHORT).show();
                finish();
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this,
                        "Erreur lors de la sauvegarde",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Lit la collection existante, ajoute le film, réécrit le fichier
    private void sauvegarderFilm(Film film) throws Exception {

        // 1. Lire la collection existante
        List<Film> collection = lireCollectionDepuisFichier();

        // 2. Vérifier si le film est déjà dans la collection
        for (Film f : collection) {
            if (f.getTitre().equals(film.getTitre())) {
                Toast.makeText(this,
                        "Ce film est déjà dans ta collection !",
                        Toast.LENGTH_SHORT).show();
                return;
            }
        }

        // 3. Ajouter le nouveau film
        collection.add(film);

        // 4. Réécrire tout le fichier
        JSONArray array = new JSONArray();
        for (Film f : collection) {
            JSONObject obj = new JSONObject();
            obj.put("titre",        f.getTitre());
            obj.put("statut",       f.getStatut());
            obj.put("note",         f.getNote());
            obj.put("cheminAffiche", f.getCheminAffiche());
            obj.put("synopsis",     f.getSynopsis());
            array.put(obj);
        }

        FileOutputStream fos = openFileOutput("collection.json", MODE_PRIVATE);
        fos.write(array.toString().getBytes());
        fos.close();
    }

    // Lire le fichier collection.json
    private List<Film> lireCollectionDepuisFichier() {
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
            // Fichier pas encore créé = normal
        } catch (Exception e) {
            e.printStackTrace();
        }
        return collection;
    }
}