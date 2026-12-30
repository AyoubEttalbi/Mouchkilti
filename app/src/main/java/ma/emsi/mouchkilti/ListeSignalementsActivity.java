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
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import java.util.ArrayList;

public class ListeSignalementsActivity extends BaseActivity {

    private final ArrayList<Signalement> signalementsList = new ArrayList<>();
    private SignalementAdapter adapter;
    private String userEmail = "Citoyen";
    private DatabaseHelper db;

    private final ActivityResultLauncher<Intent> addReportLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    Toast.makeText(this, R.string.new_report_added, Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_liste_signalements);
        db = new DatabaseHelper(this);

        if (getIntent().hasExtra("USER_EMAIL")) {
            userEmail = getIntent().getStringExtra("USER_EMAIL");
        }
        ((TextView) findViewById(R.id.tvWelcomeUser)).setText("Bienvenue : " + userEmail);

        adapter = new SignalementAdapter(this, signalementsList);
        ListView lvSignalements = findViewById(R.id.lvSignalements);
        lvSignalements.setAdapter(adapter);
        lvSignalements.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(this, DetailSignalementActivity.class);
            intent.putExtra("SIGNALEMENT_ID", signalementsList.get(position).getId());
            startActivity(intent);
        });

        findViewById(R.id.btnAjouter).setOnClickListener(v -> {
            Intent intent = new Intent(this, AddSignalementActivity.class);
            intent.putExtra("USER_EMAIL", userEmail);
            addReportLauncher.launch(intent);
        });
        findViewById(R.id.btnGoCarte).setOnClickListener(v -> openMap());
    }

    private void loadSignalements() {
        signalementsList.clear();
        signalementsList.addAll(db.getAll());
        adapter.notifyDataSetChanged();
    }

    // Appelée aussi à la première ouverture, après onCreate
    @Override
    protected void onResume() {
        super.onResume();
        loadSignalements();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        db.close();
    }

    private void openMap() {
        startActivity(new Intent(this, MapSignalementsActivity.class));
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
