package com.example.siglo;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class GameActivity extends AppCompatActivity {
    private TextView txtTotal, txtUser;
    private EditText editFicha;
    private Button btnAgregar, btnStats, btnCerrar;
    private int acumulado = 0;
    private DatabaseReference mDatabase;
    private String uid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        // Validar que el usuario esté logueado antes de proceder
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            irAlLogin();
            return;
        }

        uid = user.getUid();
        mDatabase = FirebaseDatabase.getInstance().getReference("Usuarios").child(uid);

        // Inicializar vistas
        txtTotal = findViewById(R.id.txtTotal);
        txtUser = findViewById(R.id.txtUser);
        editFicha = findViewById(R.id.editFicha);
        btnAgregar = findViewById(R.id.btnAgregar);
        btnStats = findViewById(R.id.btnStats);
        btnCerrar = findViewById(R.id.btnCerrar);

        txtUser.setText(user.getEmail());

        btnAgregar.setOnClickListener(v -> {
            String valor = editFicha.getText().toString().trim();
            if (!valor.isEmpty()) {
                try {
                    int num = Integer.parseInt(valor);
                    acumulado += num;
                    txtTotal.setText("Total: " + acumulado);
                    editFicha.setText("");
                    validarJuego();
                } catch (NumberFormatException e) {
                    Toast.makeText(this, "Ingresa un número válido", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Asegúrate de que StatisticsActivity exista en tu proyecto
        btnStats.setOnClickListener(v -> {
            Intent intent = new Intent(this, StatisticsActivity.class);
            startActivity(intent);
        });

        btnCerrar.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            irAlLogin();
        });
    }

    private void validarJuego() {
        if (acumulado >= 90 && acumulado <= 100) {
            Toast.makeText(this, "¡Ganaste!", Toast.LENGTH_SHORT).show();
            actualizarFirebase(true);
            reiniciarAcumulado();
        } else if (acumulado > 100) {
            Toast.makeText(this, "Perdiste, te pasaste.", Toast.LENGTH_SHORT).show();
            actualizarFirebase(false);
            reiniciarAcumulado();
        }
    }

    private void reiniciarAcumulado() {
        acumulado = 0;
        txtTotal.setText("Total: 0");
    }

    private void actualizarFirebase(boolean gano) {
        mDatabase.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                // Forma segura de obtener números de Firebase para evitar errores de casteo
                long jugadas = getLongValue(snapshot, "partidas");
                long ganadas = getLongValue(snapshot, "ganadas");
                long perdidas = getLongValue(snapshot, "perdidas");

                mDatabase.child("partidas").setValue(jugadas + 1);
                if (gano) {
                    mDatabase.child("ganadas").setValue(ganadas + 1);
                } else {
                    mDatabase.child("perdidas").setValue(perdidas + 1);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(GameActivity.this, "Error al guardar: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Método auxiliar para leer números de Firebase de forma segura
    private long getLongValue(DataSnapshot snapshot, String key) {
        if (snapshot.child(key).exists() && snapshot.child(key).getValue() != null) {
            return ((Number) snapshot.child(key).getValue()).longValue();
        }
        return 0;
    }

    private void irAlLogin() {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}