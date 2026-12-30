/*
 * Projet       : Mouchkilti - Signalement de problèmes urbains
 * Fichier      : AddSignalementActivity.java
 * Description  : Formulaire de déclaration d'un signalement (avec photo)
 * Responsable(s) :
 *   - Ayoub ETTALBI
 */
package ma.emsi.mouchkilti;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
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
    private static final double[] LAT = {33.5731, 34.0209, 31.6295};
    private static final double[] LON = {-7.5898, -6.8416, -7.9811};

    private EditText etTitre, etDescription, etLocalisation;
    private Spinner spCategorie, spVille;
    private RadioGroup rgUrgence;
    private Button btnDate, btnSubmit, btnPhoto;
    private TextView tvDate;
    private ImageView ivPhoto;
    private String date, imageUri;
    private Uri cameraUri;
    private DatabaseHelper db;

    private final ActivityResultLauncher<String[]> pickImage =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), this::keepGalleryPhoto);

    private final ActivityResultLauncher<Uri> takePhoto =
            registerForActivityResult(new ActivityResultContracts.TakePicture(),
                    ok -> { if (ok) showPhoto(cameraUri); });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_signalement);
        db = new DatabaseHelper(this);

        etTitre = findViewById(R.id.etTitre);
        etDescription = findViewById(R.id.etDescription);
        etLocalisation = findViewById(R.id.etLocalisation);
        spCategorie = findViewById(R.id.spCategorie);
        spVille = findViewById(R.id.spVille);
        rgUrgence = findViewById(R.id.rgUrgence);
        btnDate = findViewById(R.id.btnDate);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnPhoto = findViewById(R.id.btnPhoto);
        tvDate = findViewById(R.id.tvDateAffichee);
        ivPhoto = findViewById(R.id.ivPhotoPreview);

        fillSpinner(spCategorie, "Voirie & Chaussée", "Éclairage Public",
                "Propreté & Déchets", "Eau & Assainissement", "Espaces Verts");
        fillSpinner(spVille, VILLES);

        date = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        if (savedInstanceState != null) { // rotation de l'écran
            date = savedInstanceState.getString("date");
            String uri = savedInstanceState.getString("imageUri");
            if (uri != null) showPhoto(Uri.parse(uri));
            String camera = savedInstanceState.getString("cameraUri");
            if (camera != null) cameraUri = Uri.parse(camera);
        }
        setDateText();

        btnPhoto.setOnClickListener(v -> choosePhoto());
        btnDate.setOnClickListener(v -> pickDate());
        btnSubmit.setOnClickListener(v -> submit());
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("date", date);
        outState.putString("imageUri", imageUri);
        if (cameraUri != null) outState.putString("cameraUri", cameraUri.toString());
    }

    // Garde le droit de lire la photo après la fermeture de l'application
    private void keepGalleryPhoto(Uri uri) {
        if (uri == null) return;
        getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
        showPhoto(uri);
    }

    private void fillSpinner(Spinner spinner, String... items) {
        spinner.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, items));
    }

    private void setDateText() {
        tvDate.setText("Date : " + date);
    }

    private void showPhoto(Uri uri) {
        if (uri == null) return;
        imageUri = uri.toString();
        ivPhoto.setImageURI(uri);
        ivPhoto.setVisibility(View.VISIBLE);
    }

    private void choosePhoto() {
        String[] options = {getString(R.string.btn_take_photo), getString(R.string.photo_from_gallery)};
        new AlertDialog.Builder(this)
                .setTitle(R.string.photo_dialog_title)
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        File file = new File(getFilesDir(), "photo_" + System.currentTimeMillis() + ".jpg");
                        cameraUri = FileProvider.getUriForFile(this,
                                getPackageName() + ".fileprovider", file);
                        takePhoto.launch(cameraUri);
                    } else {
                        pickImage.launch(new String[]{"image/*"});
                    }
                })
                .show();
    }

    private void pickDate() {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, y, m, d) -> {
            date = String.format(Locale.getDefault(), "%02d/%02d/%d", d, m + 1, y);
            setDateText();
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void submit() {
        String titre = etTitre.getText().toString().trim();
        String desc = etDescription.getText().toString().trim();
        String loc = etLocalisation.getText().toString().trim();

        if (titre.isEmpty()) {
            etTitre.setError("Le titre est obligatoire");
            return;
        }
        if (loc.isEmpty()) {
            etLocalisation.setError("La localisation est requise");
            return;
        }

        int i = spVille.getSelectedItemPosition();
        String auteur = getIntent().getStringExtra("USER_EMAIL");
        Signalement s = new Signalement(
                String.valueOf(System.currentTimeMillis()), titre, desc,
                spCategorie.getSelectedItem().toString(), loc + ", " + VILLES[i],
                urgency(), date, "En attente", 0, imageUri,
                LAT[i] + (Math.random() - 0.5) / 50, LON[i] + (Math.random() - 0.5) / 50, auteur);

        new AlertDialog.Builder(this)
                .setTitle("Confirmation du signalement")
                .setMessage("Voulez-vous vraiment publier ce problème urbain ?")
                .setPositiveButton("Oui, publier", (d, w) -> {
                    if (db.ajouter(s) == -1) {
                        Toast.makeText(this, "Erreur d'enregistrement", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    setResult(RESULT_OK);
                    finish();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private String urgency() {
        RadioButton choix = findViewById(rgUrgence.getCheckedRadioButtonId());
        return choix.getText().toString();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        db.close();
    }
}
