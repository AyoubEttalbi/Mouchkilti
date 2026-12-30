/*
 * Projet       : Mouchkilti - Signalement de problèmes urbains
 * Fichier      : DatabaseHelper.java
 * Description  : Base SQLite, opérations CRUD et données initiales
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
        insert(db, new Signalement("4", "Fuite d'eau importante sur trottoir", "L'eau potable coule abondamment sur le trottoir.",
                "Eau & Assainissement", "Agdal, Rabat", "Urgente", "22/11/2026", "En attente",
                8, PHOTO + "water_leak", 33.9980, -6.8500, "équipe"));
        insert(db, new Signalement("3", "Accumulation d'ordures près de l'école", "Poubelles débordantes non ramassées.",
                "Propreté & Déchets", "Guéliz, Marrakech", "Faible", "15/11/2026", "Résolu",
                12, PHOTO + "garbage", 31.6295, -7.9811, "équipe"));
        insert(db, new Signalement("2", "Lampadaire éteint depuis 1 semaine", "Éclairage public totalement en panne dans la ruelle.",
                "Éclairage Public", "Hay Riad, Rabat", "Moyenne", "18/11/2026", "En cours",
                3, PHOTO + "streetlight", 33.9560, -6.8690, "équipe"));
        insert(db, new Signalement("1", "Gros nid-de-poule dangereux", "Un grand trou sur la chaussée causant des dégâts aux voitures.",
                "Voirie & Chaussée", "Bd Zerktouni, Casablanca", "Urgente", "20/11/2026", "En attente",
                5, PHOTO + "pothole", 33.5731, -7.5898, "équipe"));
    }

    public long ajouter(Signalement s) {
        return insert(getWritableDatabase(), s);
    }

    private long insert(SQLiteDatabase db, Signalement s) {
        ContentValues v = new ContentValues();
        v.put("id", s.getId());
        v.put("titre", s.getTitre());
        v.put("description", s.getDescription());
        v.put("categorie", s.getCategorie());
        v.put("localisation", s.getLocalisation());
        v.put("urgence", s.getUrgence());
        v.put("date", s.getDate());
        v.put("statut", s.getStatut());
        v.put("confirmations", s.getConfirmations());
        v.put("image_uri", s.getImageUri());
        v.put("latitude", s.getLatitude());
        v.put("longitude", s.getLongitude());
        v.put("auteur_email", s.getAuteurEmail());
        return db.insert(TABLE, null, v);
    }

    public ArrayList<Signalement> getAll() {
        return read(null, null);
    }

    public ArrayList<Signalement> getByAuteur(String email) {
        return email == null ? new ArrayList<>() : read("auteur_email = ?", new String[]{email});
    }

    /** Retourne null si l'identifiant n'existe pas. */
    public Signalement getById(String id) {
        ArrayList<Signalement> list = read("id = ?", new String[]{id});
        return list.isEmpty() ? null : list.get(0);
    }

    // Les colonnes sont lues dans l'ordre de CREATE TABLE
    private ArrayList<Signalement> read(String where, String[] args) {
        ArrayList<Signalement> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query(TABLE, null, where, args, null, null, "rowid DESC")) {
            while (c.moveToNext()) {
                list.add(new Signalement(
                        c.getString(0), c.getString(1), c.getString(2), c.getString(3),
                        c.getString(4), c.getString(5), c.getString(6), c.getString(7),
                        c.getInt(8), c.getString(9), c.getDouble(10), c.getDouble(11),
                        c.getString(12)));
            }
        }
        return list;
    }

    public int incrementConfirmations(String id) {
        getWritableDatabase().execSQL(
                "UPDATE " + TABLE + " SET confirmations = confirmations + 1 WHERE id = ?",
                new Object[]{id});
        Signalement s = getById(id);
        return s == null ? 0 : s.getConfirmations();
    }
}
