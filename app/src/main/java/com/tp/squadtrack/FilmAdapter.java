package com.tp.squadtrack;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;

public class FilmAdapter extends RecyclerView.Adapter<FilmAdapter.FilmViewHolder> {

    private Context context;
    private List<Film> listeFilms;

    public FilmAdapter(Context context, List<Film> listeFilms) {
        this.context = context;
        this.listeFilms = listeFilms;
    }

    @NonNull
    @Override
    public FilmViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vue = LayoutInflater.from(context)
                .inflate(R.layout.item_film, parent, false);
        return new FilmViewHolder(vue);
    }

    @Override
    public void onBindViewHolder(@NonNull FilmViewHolder holder, int position) {
        Film film = listeFilms.get(position);

        holder.tvTitre.setText(film.getTitre());
        holder.tvStatut.setText("Statut : " + film.getStatut());
        holder.ratingBar.setRating(film.getNote());

        // Chargement image depuis TMDB
        if (film.getCheminAffiche() != null && !film.getCheminAffiche().isEmpty()) {
            String urlImage = "https://image.tmdb.org/t/p/w500" + film.getCheminAffiche();
            Glide.with(context)
                    .load(urlImage)
                    .placeholder(R.drawable.ic_person)
                    .error(R.drawable.ic_person)
                    .into(holder.imgAffiche);
        }

        // Clic sur la carte → ouvre DetailActivity
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, DetailActivity.class);
                intent.putExtra("titre", film.getTitre());
                intent.putExtra("statut", film.getStatut());
                intent.putExtra("note", (double) film.getNote());
                intent.putExtra("affiche", film.getCheminAffiche());
                intent.putExtra("synopsis", film.getSynopsis());
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return listeFilms.size();
    }

    public static class FilmViewHolder extends RecyclerView.ViewHolder {
        ImageView imgAffiche;
        TextView tvTitre, tvStatut;
        RatingBar ratingBar;

        public FilmViewHolder(@NonNull View itemView) {
            super(itemView);
            imgAffiche = itemView.findViewById(R.id.imgAffiche);
            tvTitre = itemView.findViewById(R.id.tvTitreFilm);
            tvStatut = itemView.findViewById(R.id.tvStatut);
            ratingBar = itemView.findViewById(R.id.ratingBar);
        }
    }
}