package com.tp.squadtrack;

public class ResultatTMDB {
    private int id;
    private String titre;
    private String annee;
    private double noteTMDB;
    private String cheminAffiche;

    private String synopsis;

    public ResultatTMDB(int id, String titre, String annee, double noteTMDB, String cheminAffiche, String synopsis) {
        this.id = id;
        this.titre = titre;
        this.annee = annee;
        this.noteTMDB = noteTMDB;
        this.cheminAffiche = cheminAffiche;
        this.synopsis = synopsis;
    }

    public int getId() { return id; }
    public String getTitre() { return titre; }
    public String getAnnee() { return annee; }
    public double getNoteTMDB() { return noteTMDB; }
    public String getCheminAffiche() { return cheminAffiche; }



    public String getSynopsis() {
        return synopsis;
    }
}