/* 
 * Projet       : Mouchkilti - Signalement de problèmes urbains
 * Fichier      : ListeSignalementsActivity.java 
 * Description  : Accueil : liste des signalements, menu d'options et navigation
 * Responsable(s) : 
 *   - Souhail BECHCHARI
 */
package ma.emsi.mouchkilti;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import java.util.ArrayList;

public class ListeSignalementsActivity extends BaseActivity {

    private static final String PHOTO_BASE = "android.resource://ma.emsi.mouchkilti/drawable/";

    private TextView tvWelcomeUser;
    private ListView lvSignalements;
    private Button btnAjouter, btnGoCarte;
    private ArrayList<Signalement> signalementsList;
    private SignalementAdapter adapter;
    private String userEmail = "Citoyen";

    private final ActivityResultLauncher<Intent> addReportLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Signalement ajout = (Signalement) result.getData()
                            .getSerializableExtra("NEW_SIGNALEMENT");
                    if (ajout != null) {
                        signalementsList.add(0, ajout);
                        adapter.notifyDataSetChanged();
                        Toast.makeText(this, R.string.new_report_added, Toast.LENGTH_SHORT).show();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_liste_signalements);

        tvWelcomeUser = findViewById(R.id.tvWelcomeUser);
        lvSignalements = findViewById(R.id.lvSignalements);
        btnAjouter = findViewById(R.id.btnAjouter);
        btnGoCarte = findViewById(R.id.btnGoCarte);

        Intent received = getIntent();
        if (received != null && received.hasExtra("USER_EMAIL")) {
            userEmail = received.getStringExtra("USER_EMAIL");
        }
        tvWelcomeUser.setText("Bienvenue : " + userEmail);

        signalementsList = new ArrayList<>();
        signalementsList.add(new Signalement("1", "Gros nid-de-poule dangereux", "Un grand trou sur la chaussée causant des dégâts aux voitures.", "Voirie", "Bd Zerktouni, Casablanca", "Urgente", "20/11/2026", "En attente", 5, PHOTO_BASE + "pothole", 33.5731, -7.5898));
        signalementsList.add(new Signalement("2", "Lampadaire éteint depuis 1 semaine", "Éclairage public totalement en panne dans la ruelle.", "Éclairage", "Hay Riad, Rabat", "Moyenne", "18/11/2026", "En cours", 3, PHOTO_BASE + "streetlight", 34.0209, -6.8416));
        signalementsList.add(new Signalement("3", "Accumulation d'ordures près de l'école", "Poubelles débordantes non ramassées.", "Propreté", "Guéliz, Marrakech", "Faible", "15/11/2026", "Résolu", 12, PHOTO_BASE + "garbage", 31.6295, -7.9811));
        signalementsList.add(new Signalement("4", "Fuite d'eau importante sur trottoir", "L'eau potable coule abondamment sur le trottoir.", "Eau & Assainissement", "Agdal, Rabat", "Urgente", "22/11/2026", "En attente", 8, PHOTO_BASE + "water_leak", 34.0209, -6.8416));

        adapter = new SignalementAdapter(this, signalementsList);
        lvSignalements.setAdapter(adapter);

        lvSignalements.setOnItemClickListener((parent, view, position, id) -> {
            Signalement selected = signalementsList.get(position);
            Intent detailIntent = new Intent(this, DetailSignalementActivity.class);
            detailIntent.putExtra("SIGNALEMENT_OBJ", selected);
            startActivity(detailIntent);
        });

        btnAjouter.setOnClickListener(v ->
                addReportLauncher.launch(new Intent(this, AddSignalementActivity.class)));

        btnGoCarte.setOnClickListener(v -> openMap());
    }

    private void openMap() {
        Intent mapIntent = new Intent(this, MapSignalementsActivity.class);
        mapIntent.putExtra("SIGNALEMENT_LIST", signalementsList);
        startActivity(mapIntent);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_map) {
            openMap();
            return true;
        } else if (id == R.id.action_my_reports) {
            Intent intent = new Intent(this, MesSignalementsActivity.class);
            intent.putExtra("USER_EMAIL", userEmail);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_refresh) {
            adapter.notifyDataSetChanged();
            Toast.makeText(this, "Liste des signalements actualisée", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_logout) {
            Intent logoutIntent = new Intent(this, LoginActivity.class);
            startActivity(logoutIntent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
