package com.tp.squadtrack;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ParametresActivity extends AppCompatActivity {

    private EditText etNom, etCleApi;
    private Button btnSauvegarder;
    private ImageView btnVoirCle, btnRetour;
    private boolean cleVisible = false;

    // SharedPreferences pour sauvegarder les données
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parametres);

        etNom = findViewById(R.id.etNom);
        etCleApi = findViewById(R.id.etCleApi);
        btnSauvegarder = findViewById(R.id.btnSauvegarder);
        btnVoirCle = findViewById(R.id.btnVoirCle);
        btnRetour = findViewById(R.id.btnRetour);

        // Charger les données sauvegardées
        prefs = getSharedPreferences("SquadTrackPrefs", MODE_PRIVATE);
        String nomSauvegarde = prefs.getString("nom", "Sampa Sampa David Josias");
        String cleSauvegardee = prefs.getString("cleApi", "");

        etNom.setText(nomSauvegarde);
        etCleApi.setText(cleSauvegardee);

        // Bouton retour
        btnRetour.setOnClickListener(v -> finish());

        // Afficher / masquer la clé API
        btnVoirCle.setOnClickListener(v -> {
            if (cleVisible) {
                etCleApi.setTransformationMethod(
                        PasswordTransformationMethod.getInstance());
                cleVisible = false;
            } else {
                etCleApi.setTransformationMethod(
                        HideReturnsTransformationMethod.getInstance());
                cleVisible = true;
            }
        });

        // Sauvegarder avec SharedPreferences
        btnSauvegarder.setOnClickListener(v -> {
            String nom = etNom.getText().toString().trim();
            String cle = etCleApi.getText().toString().trim();

            if (nom.isEmpty()) {
                Toast.makeText(this,
                        "Entre ton nom !", Toast.LENGTH_SHORT).show();
                return;
            }

            SharedPreferences.Editor editor = prefs.edit();
            editor.putString("nom", nom);
            editor.putString("cleApi", cle);
            editor.apply();

            Toast.makeText(this,
                    "Paramètres sauvegardés ", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    // Cycle de vie - sauvegarde en cas de rotation écran
    @Override
    protected void onPause() {
        super.onPause();
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("nom", etNom.getText().toString());
        editor.apply();
    }
}