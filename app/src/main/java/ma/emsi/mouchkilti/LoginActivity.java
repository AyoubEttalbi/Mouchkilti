/* 
 * Projet       : Mouchkilti - Signalement de problèmes urbains
 * Fichier      : LoginActivity.java 
 * Description  : Interface de connexion citoyenne
 * Responsable(s) : 
 *   - Oubaydoullah ASLI
 */
package ma.emsi.mouchkilti;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.Toast;

public class LoginActivity extends BaseActivity {

    private EditText etEmail, etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        findViewById(R.id.btnLogin).setOnClickListener(v -> login());
    }

    private void login() {
        String email = etEmail.getText().toString().trim();

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showError(etEmail, "Veuillez saisir un email valide");
            return;
        }
        if (etPassword.getText().toString().trim().isEmpty()) {
            showError(etPassword, "Veuillez saisir votre mot de passe");
            return;
        }

        // Simple validation for academic demo
        Toast.makeText(this, "Connexion réussie !", Toast.LENGTH_SHORT).show();
        // Mémorise l'utilisateur connecté (pour les votes)
        getSharedPreferences("mouchkilti", MODE_PRIVATE).edit().putString("email", email).apply();
        Intent intent = new Intent(this, ListeSignalementsActivity.class);
        intent.putExtra("USER_EMAIL", email);
        startActivity(intent);
        finish();
    }

    private void showError(EditText field, String message) {
        field.setError(message);
        field.requestFocus();
    }
}
