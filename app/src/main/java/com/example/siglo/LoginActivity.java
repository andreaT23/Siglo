package com.example.siglo;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

// Estas son las que fallaban porque te faltaba el paquete correcto o la dependencia
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {
    private EditText editCorreo, editPass;
    private Button btnLogin;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // 1. Inicializar Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // 2. Si ya hay sesión activa, saltar al juego directamente
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            irAlJuego();
        }

        // 3. Referencias de la UI
        editCorreo = findViewById(R.id.editCorreo);
        editPass = findViewById(R.id.editPass);
        btnLogin = findViewById(R.id.btnLogin);

        // 4. Lógica del botón
        btnLogin.setOnClickListener(v -> {
            String email = editCorreo.getText().toString().trim();
            String pass = editPass.getText().toString().trim();

            if(!email.isEmpty() && !pass.isEmpty()) {
                loginUsuario(email, pass);
            } else {
                Toast.makeText(this, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loginUsuario(String email, String pass) {
        mAuth.signInWithEmailAndPassword(email, pass)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        irAlJuego();
                    } else {
                        // Si falla, intenta registrar automáticamente
                        mAuth.createUserWithEmailAndPassword(email, pass)
                                .addOnCompleteListener(this, taskRegistro -> {
                                    if (taskRegistro.isSuccessful()) {
                                        Toast.makeText(this, "Usuario creado", Toast.LENGTH_SHORT).show();
                                        irAlJuego();
                                    } else {
                                        String errorMsg = taskRegistro.getException() != null ?
                                                taskRegistro.getException().getMessage() :
                                                "Error desconocido";
                                        Toast.makeText(this, "Error: " + errorMsg, Toast.LENGTH_LONG).show();
                                    }
                                });
                    }
                });
    }

    private void irAlJuego() {
        Intent intent = new Intent(LoginActivity.this, GameActivity.class);
        startActivity(intent);
        finish();
    }
}