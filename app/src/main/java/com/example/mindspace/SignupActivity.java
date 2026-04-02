package com.example.mindspace;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.firestore.FirebaseFirestore;

public class SignupActivity extends AppCompatActivity {
    private static final int RC_SIGN_IN = 9001;
    private EditText etName, etEmail, etPassword;
    private RadioGroup rgAge;
    private CheckBox cbTerms;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private GoogleSignInClient mGoogleSignInClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Configure Google Sign In
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();

        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        rgAge = findViewById(R.id.rgAge);
        cbTerms = findViewById(R.id.cbTerms);
        Button btnSignup = findViewById(R.id.btnSignup);
        
        findViewById(R.id.btnGoogleLogin).setOnClickListener(v -> {
            if (cbTerms.isChecked()) {
                signInWithGoogle();
            } else {
                Toast.makeText(this, "Please accept the Terms and Privacy Policy first", Toast.LENGTH_SHORT).show();
            }
        });

        btnSignup.setOnClickListener(v -> registerUser());

        cbTerms.setOnLongClickListener(v -> {
            showTermsDialog();
            return true;
        });
    }

    private void showTermsDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.terms_of_service_title)
                .setMessage(getString(R.string.terms_of_service_content) + "\n\n" + getString(R.string.privacy_policy_content))
                .setPositiveButton("OK", null)
                .show();
    }

    private void signInWithGoogle() {
        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        startActivityForResult(signInIntent, RC_SIGN_IN);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                firebaseAuthWithGoogle(account.getIdToken(), account.getDisplayName());
            } catch (ApiException e) {
                Log.w("SignupActivity", "Google sign in failed", e);
                Toast.makeText(this, "Google Sign In Failed", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void firebaseAuthWithGoogle(String idToken, String name) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        mAuth.signInWithCredential(credential).addOnCompleteListener(this, task -> {
            if (task.isSuccessful()) {
                setupUserAndRedirect(mAuth.getCurrentUser(), name);
            } else {
                Toast.makeText(this, "Authentication Failed.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void registerUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String name = etName.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty() || name.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!cbTerms.isChecked()) {
            Toast.makeText(this, "You must agree to the Terms of Service and Privacy Policy", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(this, task -> {
            if (task.isSuccessful()) {
                setupUserAndRedirect(mAuth.getCurrentUser(), name);
            } else {
                Toast.makeText(this, "Registration Failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setupUserAndRedirect(FirebaseUser firebaseUser, String name) {
        if (firebaseUser == null) return;

        User newUser = new User();
        newUser.set_id(firebaseUser.getUid());
        newUser.setName(name);
        newUser.setEmail(firebaseUser.getEmail());
        
        int selectedId = rgAge.getCheckedRadioButtonId();
        if (selectedId == R.id.rbChild) newUser.setAge_group("Child");
        else if (selectedId == R.id.rbYoungAdult) newUser.setAge_group("YoungAdult");
        else newUser.setAge_group("Teen");
        
        newUser.setAssessment_taken(false);
        if ("admin@neurotir.com".equals(firebaseUser.getEmail())) {
            newUser.set_admin(true);
        }

        db.collection("users").document(firebaseUser.getUid()).set(newUser)
                .addOnSuccessListener(aVoid -> {
                    Intent intent = new Intent(SignupActivity.this, ConditionsInfoActivity.class);
                    intent.putExtra("FIRST_TIME", true);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(SignupActivity.this, "Error creating profile: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
