package com.tp.squadtrack;

public class Film {
    private String titre;
    private String statut;
    private float note;
    private String cheminAffiche;
    private String synopsis;

    public Film(String titre, String statut, float note, String cheminAffiche) {
        this.titre = titre;
        this.statut = statut;
        this.note = note;
        this.cheminAffiche = cheminAffiche;
        this.synopsis = "";
    }

    public Film(String titre, String statut, float note,
                String cheminAffiche, String synopsis) {
        this.titre = titre;
        this.statut = statut;
        this.note = note;
        this.cheminAffiche = cheminAffiche;
        this.synopsis = synopsis;
    }

    public String getTitre() { return titre; }
    public String getStatut() { return statut; }
    public float getNote() { return note; }
    public String getCheminAffiche() { return cheminAffiche; }
    public String getSynopsis() { return synopsis; }

    public void setTitre(String titre) { this.titre = titre; }
    public void setStatut(String statut) { this.statut = statut; }
    public void setNote(float note) { this.note = note; }
    public void setCheminAffiche(String chemin) { this.cheminAffiche = chemin; }
    public void setSynopsis(String synopsis) { this.synopsis = synopsis; }
}