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

    private TextView tvWelcomeUser;
    private ListView lvSignalements;
    private Button btnAjouter, btnGoCarte;
    private ArrayList<Signalement> signalementsList;
    private SignalementAdapter adapter;
    private String userEmail = "Citoyen";
    private DatabaseHelper db;

    private final ActivityResultLauncher<Intent> addReportLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Signalement ajout = (Signalement) result.getData()
                            .getSerializableExtra("NEW_SIGNALEMENT");
                    if (ajout != null) {
                        loadSignalements();
                        Toast.makeText(this, R.string.new_report_added, Toast.LENGTH_SHORT).show();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_liste_signalements);

        db = new DatabaseHelper(this);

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
        adapter = new SignalementAdapter(this, signalementsList);
        lvSignalements.setAdapter(adapter);
        loadSignalements();

        lvSignalements.setOnItemClickListener((parent, view, position, id) -> {
            Signalement selected = signalementsList.get(position);
            Intent detailIntent = new Intent(this, DetailSignalementActivity.class);
            detailIntent.putExtra("SIGNALEMENT_OBJ", selected);
            startActivity(detailIntent);
        });

        btnAjouter.setOnClickListener(v -> {
            Intent addIntent = new Intent(this, AddSignalementActivity.class);
            addIntent.putExtra("USER_EMAIL", userEmail);
            addReportLauncher.launch(addIntent);
        });

        btnGoCarte.setOnClickListener(v -> openMap());
    }

    private void loadSignalements() {
        signalementsList.clear();
        signalementsList.addAll(db.getAll());
        adapter.notifyDataSetChanged();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (db != null && adapter != null) {
            loadSignalements();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) {
            db.close();
        }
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
            loadSignalements();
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
