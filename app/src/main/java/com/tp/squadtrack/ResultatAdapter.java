package com.tp.squadtrack;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class ResultatAdapter extends RecyclerView.Adapter<ResultatAdapter.ResultatViewHolder> {

    private Context context;
    private List<ResultatTMDB> listeResultats;

    public ResultatAdapter(Context context, List<ResultatTMDB> listeResultats) {
        this.context = context;
        this.listeResultats = listeResultats;
    }

    @NonNull
    @Override
    public ResultatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vue = LayoutInflater.from(context).inflate(R.layout.item_resultat, parent, false);
        return new ResultatViewHolder(vue);
    }

    @Override
    public void onBindViewHolder(@NonNull ResultatViewHolder holder, int position) {
        ResultatTMDB resultat = listeResultats.get(position);

        holder.tvTitre.setText(resultat.getTitre());
        holder.tvAnnee.setText("Policier · " + resultat.getAnnee());
        holder.tvNote.setText("⭐ " + resultat.getNoteTMDB() + " TMDB");

        String chemin = resultat.getCheminAffiche();
        android.util.Log.d("IMAGE_URL", "Chemin affiche : [" + chemin + "]");

        if (chemin != null && !chemin.isEmpty()) {
            String urlImage = "https://image.tmdb.org/t/p/w500" + chemin;
            android.util.Log.d("IMAGE_URL", "URL complète : " + urlImage);
            Glide.with(context)
                    .load(urlImage)
                    .placeholder(R.drawable.ic_search)
                    .error(R.drawable.ic_search)
                    .into(holder.imgResultat);
        } else {
            holder.imgResultat.setImageResource(R.drawable.ic_search);
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, DetailActivity.class);
                intent.putExtra("titre", resultat.getTitre());
                intent.putExtra("annee", resultat.getAnnee());
                intent.putExtra("note", resultat.getNoteTMDB());
                intent.putExtra("cheminAffiche", resultat.getCheminAffiche());
                intent.putExtra("synopsis", resultat.getSynopsis());
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() { return listeResultats.size(); }

    public static class ResultatViewHolder extends RecyclerView.ViewHolder {
        ImageView imgResultat;
        TextView tvTitre, tvAnnee, tvNote;

        public ResultatViewHolder(@NonNull View itemView) {
            super(itemView);
            imgResultat = itemView.findViewById(R.id.imgResultat);
            tvTitre = itemView.findViewById(R.id.tvTitreResultat);
            tvAnnee = itemView.findViewById(R.id.tvAnnee);
            tvNote = itemView.findViewById(R.id.tvNoteTMDB);
        }
    }
}