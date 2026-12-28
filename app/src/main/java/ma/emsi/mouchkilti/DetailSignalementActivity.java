/* 
 * Projet       : Mouchkilti - Signalement de problèmes urbains
 * Fichier      : DetailSignalementActivity.java 
 * Description  : Affichage des détails d'un problème avec Intent, vote citoyen et PopupMenu
 * Responsable(s) : 
 *   - Yassine Lamghari El Kossori
 */
package ma.emsi.mouchkilti;

import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.PopupMenu;
import androidx.core.content.ContextCompat;

public class DetailSignalementActivity extends BaseActivity {

    private TextView tvTitre, tvCategorie, tvLocalisation, tvDate, tvStatut, tvDesc;
    private TextView tvPhotoPlaceholder;
    private ImageView ivDetailPhoto;
    private Button btnSoutenir, btnActionsPopup, btnRetourDetail;
    private Signalement currentSignalement;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_signalement);

        db = new DatabaseHelper(this);

        tvTitre = findViewById(R.id.tvDetailTitre);
        tvCategorie = findViewById(R.id.tvDetailCategorie);
        tvLocalisation = findViewById(R.id.tvDetailLocalisation);
        tvDate = findViewById(R.id.tvDetailDate);
        tvStatut = findViewById(R.id.tvDetailStatut);
        tvDesc = findViewById(R.id.tvDetailDesc);
        ivDetailPhoto = findViewById(R.id.ivDetailPhoto);
        tvPhotoPlaceholder = findViewById(R.id.tvPhotoPlaceholder);
        btnSoutenir = findViewById(R.id.btnSoutenir);
        btnActionsPopup = findViewById(R.id.btnActionsPopup);
        btnRetourDetail = findViewById(R.id.btnRetourDetail);

        // Reception de l'objet transmis via Intent
        if (getIntent() != null && getIntent().hasExtra("SIGNALEMENT_OBJ")) {
            currentSignalement = (Signalement) getIntent().getSerializableExtra("SIGNALEMENT_OBJ");
            if (currentSignalement != null) {
                tvTitre.setText(currentSignalement.getTitre());
                tvCategorie.setText("Catégorie : " + currentSignalement.getCategorie());
                tvLocalisation.setText("Lieu : " + currentSignalement.getLocalisation());
                tvDate.setText("Date : " + currentSignalement.getDate());
                String statut = currentSignalement.getStatut();
                tvStatut.setText("Statut : " + statut);
                if ("Résolu".equals(statut)) {
                    tvStatut.setBackgroundResource(R.drawable.bg_pill_resolved);
                    tvStatut.setTextColor(ContextCompat.getColor(this, R.color.status_resolved_color));
                } else if ("En cours".equals(statut)) {
                    tvStatut.setBackgroundResource(R.drawable.bg_pill_progress);
                    tvStatut.setTextColor(ContextCompat.getColor(this, R.color.status_in_progress_color));
                } else {
                    tvStatut.setBackgroundResource(R.drawable.bg_pill_pending);
                    tvStatut.setTextColor(ContextCompat.getColor(this, R.color.status_pending_color));
                }
                tvDesc.setText(currentSignalement.getDescription());
                btnSoutenir.setText("Je confirme ce problème (" + currentSignalement.getConfirmations() + " votes)");

                String imageUri = currentSignalement.getImageUri();
                if (imageUri != null && !imageUri.isEmpty()) {
                    try {
                        ivDetailPhoto.setImageURI(Uri.parse(imageUri));
                        tvPhotoPlaceholder.setVisibility(View.GONE);
                    } catch (Exception ignored) {
                    }
                }
            }
        }

        // Action de soutien (+1 vote)
        btnSoutenir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (currentSignalement != null) {
                    int votes = db.incrementConfirmations(currentSignalement.getId());
                    currentSignalement.incrementConfirmations();
                    btnSoutenir.setText("Je confirme ce problème (" + votes + " votes)");
                    Toast.makeText(DetailSignalementActivity.this, "Merci pour votre confirmation citoyenne !", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // PopupMenu
        btnActionsPopup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PopupMenu popup = new PopupMenu(DetailSignalementActivity.this, btnActionsPopup);
                popup.getMenu().add("Partager le signalement");
                popup.getMenu().add("Signaler comme faux incident");
                popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                    @Override
                    public boolean onMenuItemClick(MenuItem item) {
                        Toast.makeText(DetailSignalementActivity.this, item.getTitle() + " effectué", Toast.LENGTH_SHORT).show();
                        return true;
                    }
                });
                popup.show();
            }
        });

        btnRetourDetail.setOnClickListener(v -> finish());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) {
            db.close();
        }
    }
}
