/* 
 * Projet       : Mouchkilti - Signalement de problèmes urbains
 * Fichier      : DetailSignalementActivity.java 
 * Description  : Affichage des détails d'un problème avec Intent, vote citoyen et PopupMenu
 * Responsable(s) : 
 *   - Yassine Lamghari El Kossori
 */
package ma.emsi.mouchkilti;

import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.widget.PopupMenu;

public class DetailSignalementActivity extends BaseActivity {

    private DatabaseHelper db;
    private Button btnSoutenir;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_signalement);
        db = new DatabaseHelper(this);

        // Réception de l'identifiant transmis via Intent, lecture dans la base
        String id = getIntent().getStringExtra("SIGNALEMENT_ID");
        Signalement signalement = db.getById(id);
        if (signalement == null) {
            finish();
            return;
        }

        setText(R.id.tvDetailTitre, signalement.getTitre());
        setText(R.id.tvDetailCategorie, "Catégorie : " + signalement.getCategorie());
        setText(R.id.tvDetailLocalisation, "Lieu : " + signalement.getLocalisation());
        setText(R.id.tvDetailDate, "Date : " + signalement.getDate());
        setText(R.id.tvDetailStatut, "Statut : " + signalement.getStatut());
        SignalementAdapter.styleStatut(findViewById(R.id.tvDetailStatut), signalement.getStatut());
        setText(R.id.tvDetailDesc, signalement.getDescription());
        showPhoto(signalement.getImageUri());

        btnSoutenir = findViewById(R.id.btnSoutenir);
        showVotes(signalement.getConfirmations());
        // Un seul vote par utilisateur et par signalement
        SharedPreferences prefs = getSharedPreferences("mouchkilti", MODE_PRIVATE);
        String voteKey = "vote:" + prefs.getString("email", "") + ":" + id;
        btnSoutenir.setEnabled(!prefs.getBoolean(voteKey, false));
        btnSoutenir.setOnClickListener(v -> {
            db.incrementConfirmations(id);
            showVotes(db.getById(id).getConfirmations());
            prefs.edit().putBoolean(voteKey, true).apply();
            btnSoutenir.setEnabled(false);
            Toast.makeText(this, "Merci pour votre confirmation citoyenne !", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnActionsPopup).setOnClickListener(this::showActions);
        findViewById(R.id.btnRetourDetail).setOnClickListener(v -> finish());
    }

    private void setText(int viewId, String text) {
        ((TextView) findViewById(viewId)).setText(text);
    }

    private void showVotes(int votes) {
        btnSoutenir.setText("Je confirme ce problème (" + votes + " votes)");
    }

    private void showPhoto(String imageUri) {
        if (imageUri == null) return;
        ImageView photo = findViewById(R.id.ivDetailPhoto);
        photo.setImageURI(Uri.parse(imageUri));
        if (photo.getDrawable() != null) {
            findViewById(R.id.tvPhotoPlaceholder).setVisibility(View.GONE);
        }
    }

    private void showActions(View anchor) {
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenu().add("Partager le signalement");
        popup.getMenu().add("Signaler comme faux incident");
        popup.setOnMenuItemClickListener(item -> {
            Toast.makeText(this, item.getTitle() + " effectué", Toast.LENGTH_SHORT).show();
            return true;
        });
        popup.show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        db.close();
    }
}
