/*
 * Projet       : Mouchkilti - Signalement de problèmes urbains
 * Fichier      : DatabaseHelper.java
 * Description  : Base SQLite, opérations CRUD et données initiales
 * Responsable(s) :
 *   - Ayoub ETTALBI
 */
package ma.emsi.mouchkilti;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB = "mouchkilti.db";
    private static final int VERSION = 1;
    private static final String TABLE = "signalements";
    private static final String PHOTO = "android.resource://ma.emsi.mouchkilti/drawable/";

    public DatabaseHelper(Context context) {
        super(context, DB, null, VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " (" +
                "id TEXT PRIMARY KEY, titre TEXT, description TEXT, categorie TEXT, " +
                "localisation TEXT, urgence TEXT, date TEXT, statut TEXT, " +
                "confirmations INTEGER, image_uri TEXT, latitude REAL, " +
                "longitude REAL, auteur_email TEXT)");
        seed(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    private void seed(SQLiteDatabase db) {
        add(db, "4", "Fuite d'eau importante sur trottoir", "L'eau potable coule abondamment sur le trottoir.",
                "Eau & Assainissement", "Agdal, Rabat", "Urgente", "22/11/2026", "En attente",
                8, PHOTO + "water_leak", 34.0209, -6.8416, "équipe");
        add(db, "3", "Accumulation d'ordures près de l'école", "Poubelles débordantes non ramassées.",
                "Propreté", "Guéliz, Marrakech", "Faible", "15/11/2026", "Résolu",
                12, PHOTO + "garbage", 31.6295, -7.9811, "équipe");
        add(db, "2", "Lampadaire éteint depuis 1 semaine", "Éclairage public totalement en panne dans la ruelle.",
                "Éclairage", "Hay Riad, Rabat", "Moyenne", "18/11/2026", "En cours",
                3, PHOTO + "streetlight", 34.0209, -6.8416, "équipe");
        add(db, "1", "Gros nid-de-poule dangereux", "Un grand trou sur la chaussée causant des dégâts aux voitures.",
                "Voirie", "Bd Zerktouni, Casablanca", "Urgente", "20/11/2026", "En attente",
                5, PHOTO + "pothole", 33.5731, -7.5898, "équipe");
    }

    public long ajouter(Signalement s) {
        return add(getWritableDatabase(), s.getId(), s.getTitre(), s.getDescription(),
                s.getCategorie(), s.getLocalisation(), s.getUrgence(), s.getDate(), s.getStatut(),
                s.getConfirmations(), s.getImageUri(), s.getLatitude(), s.getLongitude(), s.getAuteurEmail());
    }

    private long add(SQLiteDatabase db, String id, String titre, String desc, String cat,
                     String loc, String urgence, String date, String statut, int votes,
                     String image, double lat, double lon, String auteur) {
        ContentValues v = new ContentValues();
        v.put("id", id); v.put("titre", titre); v.put("description", desc);
        v.put("categorie", cat); v.put("localisation", loc); v.put("urgence", urgence);
        v.put("date", date); v.put("statut", statut); v.put("confirmations", votes);
        v.put("image_uri", image); v.put("latitude", lat); v.put("longitude", lon);
        v.put("auteur_email", auteur);
        return db.insert(TABLE, null, v);
    }

    public ArrayList<Signalement> getAll() {
        return read(null, null);
    }

    public ArrayList<Signalement> getByAuteur(String email) {
        return email == null ? new ArrayList<>() : read("auteur_email = ?", new String[]{email});
    }

    private ArrayList<Signalement> read(String where, String[] args) {
        ArrayList<Signalement> list = new ArrayList<>();
        Cursor c = getReadableDatabase().query(TABLE, null, where, args, null, null, "rowid DESC");
        try {
            while (c.moveToNext()) {
                list.add(new Signalement(
                        c.getString(c.getColumnIndexOrThrow("id")),
                        c.getString(c.getColumnIndexOrThrow("titre")),
                        c.getString(c.getColumnIndexOrThrow("description")),
                        c.getString(c.getColumnIndexOrThrow("categorie")),
                        c.getString(c.getColumnIndexOrThrow("localisation")),
                        c.getString(c.getColumnIndexOrThrow("urgence")),
                        c.getString(c.getColumnIndexOrThrow("date")),
                        c.getString(c.getColumnIndexOrThrow("statut")),
                        c.getInt(c.getColumnIndexOrThrow("confirmations")),
                        c.getString(c.getColumnIndexOrThrow("image_uri")),
                        c.getDouble(c.getColumnIndexOrThrow("latitude")),
                        c.getDouble(c.getColumnIndexOrThrow("longitude")),
                        c.getString(c.getColumnIndexOrThrow("auteur_email"))));
            }
        } finally {
            c.close();
        }
        return list;
    }

    public int incrementConfirmations(String id) {
        getWritableDatabase().execSQL(
                "UPDATE " + TABLE + " SET confirmations = confirmations + 1 WHERE id = ?",
                new Object[]{id});
        Cursor c = getReadableDatabase().query(TABLE, new String[]{"confirmations"},
                "id = ?", new String[]{id}, null, null, null);
        try {
            return c.moveToFirst() ? c.getInt(0) : 0;
        } finally {
            c.close();
        }
    }
}
