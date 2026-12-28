/*
 * Projet       : Mouchkilti - Signalement de problèmes urbains
 * Fichier      : AddSignalementActivity.java
 * Description  : Formulaire de déclaration d'un signalement (avec photo)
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

    private final ActivityResultLauncher<String> pickImage =
            registerForActivityResult(new ActivityResultContracts.GetContent(), this::showPhoto);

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
        setDateText();

        btnPhoto.setOnClickListener(v -> choosePhoto());
        btnDate.setOnClickListener(v -> pickDate());
        btnSubmit.setOnClickListener(v -> submit());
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
                        File file = new File(getCacheDir(), "photo_" + System.currentTimeMillis() + ".jpg");
                        cameraUri = FileProvider.getUriForFile(this,
                                getPackageName() + ".fileprovider", file);
                        takePhoto.launch(cameraUri);
                    } else {
                        pickImage.launch("image/*");
                    }
                })
                .show();
    }

    private void pickDate() {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, y, m, d) -> {
            date = d + "/" + (m + 1) + "/" + y;
            setDateText();
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void submit() {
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

        int i = spVille.getSelectedItemPosition();
        String auteur = getIntent().getStringExtra("USER_EMAIL");
        final Signalement s = new Signalement(
                String.valueOf(System.currentTimeMillis()), titre, desc,
                spCategorie.getSelectedItem().toString(), loc + ", " + VILLES[i],
                urgency(), date, "En attente", 0, imageUri, LAT[i], LON[i], auteur);

        new AlertDialog.Builder(this)
                .setTitle("Confirmation du signalement")
                .setMessage("Voulez-vous vraiment publier ce problème urbain ?")
                .setPositiveButton("Oui, publier", (DialogInterface d, int w) -> {
                    if (db.ajouter(s) == -1) {
                        Toast.makeText(this, "Erreur d'enregistrement", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Intent result = new Intent();
                    result.putExtra("NEW_SIGNALEMENT", s);
                    setResult(RESULT_OK, result);
                    finish();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private String urgency() {
        int id = rgUrgence.getCheckedRadioButtonId();
        if (id == R.id.rbFaible) return "Faible";
        if (id == R.id.rbUrgente) return "Urgente";
        return "Moyenne";
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        db.close();
    }
}
