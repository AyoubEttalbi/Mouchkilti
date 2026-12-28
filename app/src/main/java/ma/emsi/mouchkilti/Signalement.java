/*
 * Projet       : Mouchkilti - Signalement de problèmes urbains
 * Fichier      : Signalement.java
 * Description  : Modèle de données d'un signalement urbain
 * Responsable(s) :
 *   - Ayoub ETTALBI
 */
package ma.emsi.mouchkilti;

import java.io.Serializable;

public class Signalement implements Serializable {
    private String id;
    private String titre;
    private String description;
    private String categorie;
    private String localisation;
    private String urgence;
    private String date;
    private String statut;
    private int confirmations;
    private String imageUri;
    private String auteurEmail;
    private double latitude;
    private double longitude;

    public Signalement(String id, String titre, String description, String categorie,
                       String localisation, String urgence, String date, String statut,
                       int confirmations, String imageUri, double latitude, double longitude,
                       String auteurEmail) {
        this.id = id;
        this.titre = titre;
        this.description = description;
        this.categorie = categorie;
        this.localisation = localisation;
        this.urgence = urgence;
        this.date = date;
        this.statut = statut;
        this.confirmations = confirmations;
        this.imageUri = imageUri;
        this.latitude = latitude;
        this.longitude = longitude;
        this.auteurEmail = auteurEmail;
    }

    public String getId() { return id; }
    public String getTitre() { return titre; }
    public String getDescription() { return description; }
    public String getCategorie() { return categorie; }
    public String getLocalisation() { return localisation; }
    public String getUrgence() { return urgence; }
    public String getDate() { return date; }
    public String getStatut() { return statut; }
    public int getConfirmations() { return confirmations; }
    public String getImageUri() { return imageUri; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public String getAuteurEmail() { return auteurEmail; }

    public void incrementConfirmations() {
        confirmations++;
    }
}
