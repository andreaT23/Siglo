package com.example.siglo;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull; // Importante para quitar advertencias
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

import java.util.Locale;

public class StatisticsActivity extends AppCompatActivity {
    private TextView tJugadas, tGanadas, tPerdidas, tPorcentaje;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        // 1. Evitar NullPointerException al obtener el UID
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            finish(); // Si no hay usuario, cerramos la actividad
            return;
        }

        String uid = user.getUid();
        mDatabase = FirebaseDatabase.getInstance().getReference("Usuarios").child(uid);

        // 2. Inicialización de vistas (Asegúrate que estos IDs existan en tu XML)
        tJugadas = findViewById(R.id.tJugadas);
        tGanadas = findViewById(R.id.tGanadas);
        tPerdidas = findViewById(R.id.tPerdidas);
        tPorcentaje = findViewById(R.id.tPorcentaje);
        Button btnLimpiar = findViewById(R.id.btnLimpiar);
        Button btnVolver = findViewById(R.id.btnVolver);

        mDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // 3. Evitar Unboxing NullPointer usando valores por defecto
                    Long pVal = snapshot.child("partidas").getValue(Long.class);
                    Long gVal = snapshot.child("ganadas").getValue(Long.class);
                    Long lVal = snapshot.child("perdidas").getValue(Long.class);

                    long p = (pVal != null) ? pVal : 0;
                    long g = (gVal != null) ? gVal : 0;
                    long lost = (lVal != null) ? lVal : 0;

                    tJugadas.setText(String.valueOf(p));
                    tGanadas.setText(String.valueOf(g));
                    tPerdidas.setText(String.valueOf(lost));

                    // 4. Cálculo de porcentaje y uso de Locale para evitar bugs
                    double porc = (p > 0) ? ((double) g / p) * 100 : 0;
                    tPorcentaje.setText(String.format(Locale.getDefault(), "%.0f%%", porc));
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Manejar error si es necesario
            }
        });

        btnLimpiar.setOnClickListener(v -> {
            mDatabase.child("partidas").setValue(0);
            mDatabase.child("ganadas").setValue(0);
            mDatabase.child("perdidas").setValue(0);
        });

        btnVolver.setOnClickListener(v -> finish());
    }
}