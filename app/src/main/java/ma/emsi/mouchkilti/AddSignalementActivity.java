/* 
 * Projet       : Mouchkilti - Signalement de problèmes urbains
 * Fichier      : AddSignalementActivity.java 
 * Description  : Formulaire de création d'un signalement (catégorie, ville, urgence, date, photo)
 * Responsable(s) : 
 *   - Ayoub ETTALBI
 */
package ma.emsi.mouchkilti;

import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.FileProvider;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AddSignalementActivity extends BaseActivity {

    private static final String[] VILLES = {"Casablanca", "Rabat", "Marrakech"};
    private static final double[] VILLES_LAT = {33.5731, 34.0209, 31.6295};
    private static final double[] VILLES_LON = {-7.5898, -6.8416, -7.9811};

    private EditText etTitre, etDescription, etLocalisation;
    private Spinner spCategorie, spVille;
    private RadioGroup rgUrgence;
    private Button btnDate, btnSubmit, btnPhoto;
    private TextView tvDateAffichee;
    private ImageView ivPhotoPreview;
    private String selectedDate;
    private String selectedImageUri;
    private Uri cameraPhotoUri;

    private final ActivityResultLauncher<String> pickImage =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedImageUri = uri.toString();
                    ivPhotoPreview.setImageURI(uri);
                    ivPhotoPreview.setVisibility(View.VISIBLE);
                    try {
                        getContentResolver().takePersistableUriPermission(
                                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    } catch (SecurityException ignored) {
                    }
                }
            });

    private final ActivityResultLauncher<Uri> takePhotoLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), taken -> {
                if (taken && cameraPhotoUri != null) {
                    selectedImageUri = cameraPhotoUri.toString();
                    ivPhotoPreview.setImageURI(cameraPhotoUri);
                    ivPhotoPreview.setVisibility(View.VISIBLE);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_signalement);

        etTitre = findViewById(R.id.etTitre);
        etDescription = findViewById(R.id.etDescription);
        etLocalisation = findViewById(R.id.etLocalisation);
        spCategorie = findViewById(R.id.spCategorie);
        spVille = findViewById(R.id.spVille);
        rgUrgence = findViewById(R.id.rgUrgence);
        btnDate = findViewById(R.id.btnDate);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnPhoto = findViewById(R.id.btnPhoto);
        tvDateAffichee = findViewById(R.id.tvDateAffichee);
        ivPhotoPreview = findViewById(R.id.ivPhotoPreview);

        String[] categories = {"Voirie & Chaussée", "Éclairage Public", "Propreté & Déchets",
                "Eau & Assainissement", "Espaces Verts"};
        spCategorie.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, categories));
        spVille.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, VILLES));

        selectedDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        tvDateAffichee.setText("Date : " + selectedDate);

        btnPhoto.setOnClickListener(v -> showPhotoSourceDialog());

        btnDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            DatePickerDialog dialog = new DatePickerDialog(this, (view, y, m, d) -> {
                selectedDate = d + "/" + (m + 1) + "/" + y;
                tvDateAffichee.setText("Date : " + selectedDate);
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
            dialog.show();
        });

        btnSubmit.setOnClickListener(v -> {
            String titre = etTitre.getText().toString().trim();
            String desc = etDescription.getText().toString().trim();
            String loc = etLocalisation.getText().toString().trim();

            if (TextUtils.isEmpty(titre)) {
                etTitre.setError("Le titre est obligatoire");
                return;
            }
            if (TextUtils.isEmpty(loc)) {
                etLocalisation.setError("La localisation est requise");
                return;
            }

            int villeIndex = spVille.getSelectedItemPosition();
            final Signalement nouveau = new Signalement(
                    String.valueOf(System.currentTimeMillis()), titre, desc,
                    spCategorie.getSelectedItem().toString(),
                    loc + ", " + VILLES[villeIndex], selectedUrgency(), selectedDate,
                    "En attente", 0, selectedImageUri,
                    VILLES_LAT[villeIndex], VILLES_LON[villeIndex]);

            new AlertDialog.Builder(this)
                    .setTitle("Confirmation du signalement")
                    .setMessage("Voulez-vous vraiment publier ce problème urbain aux services communaux ?")
                    .setPositiveButton("Oui, publier", (DialogInterface dialog, int which) -> {
                        Intent result = new Intent();
                        result.putExtra("NEW_SIGNALEMENT", nouveau);
                        setResult(RESULT_OK, result);
                        finish();
                    })
                    .setNegativeButton("Annuler", null)
                    .show();
        });
    }

    private void showPhotoSourceDialog() {
        CharSequence[] options = {
                getString(R.string.btn_take_photo),
                getString(R.string.photo_from_gallery)
        };
        new AlertDialog.Builder(this)
                .setTitle(R.string.photo_dialog_title)
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        File photoFile = new File(getCacheDir(),
                                "signalement_" + System.currentTimeMillis() + ".jpg");
                        cameraPhotoUri = FileProvider.getUriForFile(this,
                                getPackageName() + ".fileprovider", photoFile);
                        takePhotoLauncher.launch(cameraPhotoUri);
                    } else {
                        pickImage.launch("image/*");
                    }
                })
                .show();
    }

    private String selectedUrgency() {
        int checked = rgUrgence.getCheckedRadioButtonId();
        if (checked == R.id.rbFaible) {
            return "Faible";
        }
        if (checked == R.id.rbUrgente) {
            return "Urgente";
        }
        return "Moyenne";
    }
}
