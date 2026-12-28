/*
 * Projet       : Mouchkilti - Signalement de problèmes urbains
 * Fichier      : MesSignalementsActivity.java
 * Description  : Mes signalements + démonstration du cycle de vie
 * Responsable(s) :
 *   - Ayoub ETTALBI
 */
package ma.emsi.mouchkilti;

import android.os.Bundle;
import android.util.Log;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

public class MesSignalementsActivity extends BaseActivity {

    private static final String TAG = "Mouchkilti_Lifecycle";

    private DatabaseHelper db;
    private ArrayList<Signalement> mesList;
    private SignalementAdapter adapter;
    private String email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mes_signalements);
        log("onCreate");
        db = new DatabaseHelper(this);

        email = getIntent().getStringExtra("USER_EMAIL");
        if (email != null) {
            ((TextView) findViewById(R.id.tvMesSignalementsSub))
                    .setText("Signalements déclarés par : " + email);
            seedMine();
        }

        mesList = new ArrayList<>();
        adapter = new SignalementAdapter(this, mesList);
        ((ListView) findViewById(R.id.lvMesSignalements)).setAdapter(adapter);
        refresh();
        findViewById(R.id.btnFermerMesSig).setOnClickListener(v -> finish());
    }

    private void seedMine() {
        if (!db.getByAuteur(email).isEmpty()) return;
        db.ajouter(new Signalement("101", "Mon signalement : Poubelles débordantes",
                "Déchets accumulés devant mon immeuble.", "Propreté", "Rabat, Hassan",
                "Faible", "21/11/2026", "En attente", 2, null, 34.0209, -6.8416, email));
        db.ajouter(new Signalement("102", "Mon signalement : Fuite canalisation",
                "Fuite d'eau sur le trottoir.", "Eau & Assainissement", "Rabat, Agdal",
                "Urgente", "19/11/2026", "En cours", 7, null, 34.0209, -6.8416, email));
    }

    private void refresh() {
        mesList.clear();
        mesList.addAll(email != null ? db.getByAuteur(email) : db.getAll());
        adapter.notifyDataSetChanged();
    }

    private void log(String method) {
        Log.d(TAG, "MesSignalementsActivity: " + method + "() appelé");
    }

    @Override protected void onStart()    { super.onStart();    log("onStart"); }
    @Override protected void onResume()   { super.onResume();   log("onResume"); refresh();
        Toast.makeText(this, "Statut de vos signalements actualisé", Toast.LENGTH_SHORT).show(); }
    @Override protected void onPause()    { super.onPause();    log("onPause"); }
    @Override protected void onStop()     { super.onStop();     log("onStop"); }
    @Override protected void onDestroy()  { super.onDestroy();  log("onDestroy"); db.close(); }
}
