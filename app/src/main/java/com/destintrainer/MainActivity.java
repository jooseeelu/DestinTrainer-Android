package com.destintrainer;

import android.os.Bundle;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.destintrainer.fragments.ClientesFragment;
import com.destintrainer.fragments.NotificacionesFragment;
import com.destintrainer.fragments.PerfilFragment;
import com.destintrainer.fragments.ReservasFragment;
import com.destintrainer.fragments.ResenasFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private ListenerRegistration badgeListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottom_navigation);
        loadFragment(new ReservasFragment());
        escucharBadgePendientes();

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment = null;
            int id = item.getItemId();

            if (id == R.id.nav_reservas) {
                fragment = new ReservasFragment();
            } else if (id == R.id.nav_clientes) {
                fragment = new ClientesFragment();
            } else if (id == R.id.nav_resenas) {
                fragment = new ResenasFragment();
            } else if (id == R.id.nav_notificaciones) {
                // Limpiar badge al entrar
                bottomNav.removeBadge(R.id.nav_notificaciones);
                fragment = new NotificacionesFragment();
            } else if (id == R.id.nav_perfil) {
                fragment = new PerfilFragment();
            }

            if (fragment != null) {
                loadFragment(fragment);
                return true;
            }
            return false;
        });
    }

    private void escucharBadgePendientes() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        badgeListener = db.collection("notificaciones")
                .whereEqualTo("leida", false)
                .addSnapshotListener((snapshots, error) -> {
                    if (snapshots == null) return;
                    int count = snapshots.size();
                    if (count > 0) {
                        bottomNav.getOrCreateBadge(R.id.nav_notificaciones).setNumber(count);
                    } else {
                        bottomNav.removeBadge(R.id.nav_notificaciones);
                    }
                });
    }

    public void navegarATab(int itemId) {
        bottomNav.setSelectedItemId(itemId);
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (badgeListener != null) badgeListener.remove();
    }
}