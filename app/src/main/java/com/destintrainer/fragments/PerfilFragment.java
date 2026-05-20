package com.destintrainer.fragments;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Shader;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.destintrainer.R;
import com.destintrainer.activities.LoginActivity;
import com.destintrainer.views.GraficaReservasView;
import com.destintrainer.views.GraficaClientesView;
import com.destintrainer.views.GraficaResenasView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class PerfilFragment extends Fragment {

    private static final String PREFS      = "destin_prefs";
    private static final String KEY_NOMBRE = "nombre_personalizado";
    private static final String FOTO_FILE  = "foto_perfil.jpg";

    private TextView tvNombre, tvIniciales, tvEmail;
    private ImageView ivFotoPerfil;
    private View avatarContainer;

    private ActivityResultLauncher<Intent> galeriaLauncher;
    private ActivityResultLauncher<Intent> camaraLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        galeriaLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null)
                        guardarFotoDesdeUri(result.getData().getData());
                });

        camaraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Bitmap foto = (Bitmap) result.getData().getExtras().get("data");
                        if (foto != null) guardarFotoDesdeBitmap(foto);
                    }
                });
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_perfil, container, false);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);

        tvEmail         = view.findViewById(R.id.tvEmail);
        tvNombre        = view.findViewById(R.id.tvNombre);
        tvIniciales     = view.findViewById(R.id.tvIniciales);
        ivFotoPerfil    = view.findViewById(R.id.ivFotoPerfil);
        avatarContainer = view.findViewById(R.id.avatarContainer);

        TextView tvTotalReservas = view.findViewById(R.id.tvTotalReservas);
        TextView tvTotalClientes = view.findViewById(R.id.tvTotalClientes);
        TextView tvTotalResenas  = view.findViewById(R.id.tvTotalResenas);
        Button btnCerrarSesion   = view.findViewById(R.id.btnCerrarSesion);
        GraficaReservasView grafica = view.findViewById(R.id.graficaReservas);
        GraficaClientesView graficaClientes = view.findViewById(R.id.graficaClientes);
        GraficaResenasView graficaResenas = view.findViewById(R.id.graficaResenas);

        // Cards de stats clickables para navegar
        LinearLayout cardReservas = (LinearLayout) tvTotalReservas.getParent();
        LinearLayout cardClientes = (LinearLayout) tvTotalClientes.getParent();
        LinearLayout cardResenas  = (LinearLayout) tvTotalResenas.getParent();

        cardReservas.setClickable(true);
        cardReservas.setFocusable(true);
        cardReservas.setOnClickListener(v -> navegarA(0)); // tab Reservas

        cardClientes.setClickable(true);
        cardClientes.setFocusable(true);
        cardClientes.setOnClickListener(v -> navegarA(1)); // tab Clientes

        cardResenas.setClickable(true);
        cardResenas.setFocusable(true);
        cardResenas.setOnClickListener(v -> navegarA(2)); // tab Reseñas

        if (user != null) {
            String email = user.getEmail() != null ? user.getEmail() : "";
            tvEmail.setText(email);
        }

        String nombreGuardado = prefs.getString(KEY_NOMBRE, null);
        if (nombreGuardado != null && !nombreGuardado.isEmpty()) {
            tvNombre.setText(nombreGuardado);
            tvIniciales.setText(String.valueOf(nombreGuardado.charAt(0)).toUpperCase());
        } else if (user != null) {
            String email = user.getEmail() != null ? user.getEmail() : "";
            String nombre = email.contains("@") ? email.split("@")[0] : email;
            nombre = nombre.substring(0, 1).toUpperCase() + nombre.substring(1);
            tvNombre.setText(nombre);
            tvIniciales.setText(String.valueOf(nombre.charAt(0)).toUpperCase());
        }

        cargarFotoGuardada();

        tvNombre.setOnClickListener(v -> {
            EditText et = new EditText(requireContext());
            et.setText(tvNombre.getText());
            et.setTextColor(0xFFf5f5f5);
            et.setBackgroundColor(0xFF1a1a1a);
            et.setPadding(30, 20, 30, 20);
            new AlertDialog.Builder(requireContext())
                    .setTitle("Editar nombre")
                    .setView(et)
                    .setPositiveButton("Guardar", (d, w) -> {
                        String nuevo = et.getText().toString().trim();
                        if (!nuevo.isEmpty()) {
                            prefs.edit().putString(KEY_NOMBRE, nuevo).apply();
                            tvNombre.setText(nuevo);
                            tvIniciales.setText(String.valueOf(nuevo.charAt(0)).toUpperCase());
                            actualizarAvatar();
                        }
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });

        avatarContainer.setOnClickListener(v -> {
            File file = new File(requireContext().getFilesDir(), FOTO_FILE);
            if (file.exists()) {
                new AlertDialog.Builder(requireContext())
                        .setTitle("Foto de perfil")
                        .setItems(new String[]{"Ver foto", "Cambiar desde galeria", "Hacer foto", "Eliminar foto"}, (d, pos) -> {
                            if (pos == 0) mostrarFotoGrande();
                            else if (pos == 1) abrirGaleria();
                            else if (pos == 2) abrirCamara();
                            else eliminarFoto();
                        }).show();
            } else {
                new AlertDialog.Builder(requireContext())
                        .setTitle("Añadir foto de perfil")
                        .setItems(new String[]{"Elegir de galeria", "Hacer foto"}, (d, pos) -> {
                            if (pos == 0) abrirGaleria();
                            else abrirCamara();
                        }).show();
            }
        });

        // Cargar stats y gráfica de reservas
        db.collection("reservas").get().addOnSuccessListener(snap -> {
            int p = 0, c = 0, ca = 0, co = 0;
            for (var doc : snap.getDocuments()) {
                String estado = doc.getString("estado");
                if ("pendiente".equals(estado)) p++;
                else if ("confirmada".equals(estado)) c++;
                else if ("cancelada".equals(estado)) ca++;
                else if ("completada".equals(estado)) co++;
            }
            tvTotalReservas.setText(String.valueOf(snap.size()));
            if (grafica != null) grafica.setDatos(p, c, ca, co);
        });

        db.collection("clientes").get().addOnSuccessListener(s -> {
            tvTotalClientes.setText(String.valueOf(s.size()));
            int n1 = 0, n2 = 0, n3 = 0, n4 = 0, n5 = 0;
            for (var doc : s.getDocuments()) {
                Long nivel = doc.getLong("nivel");
                if (nivel == null) continue;
                switch (nivel.intValue()) {
                    case 1: n1++; break;
                    case 2: n2++; break;
                    case 3: n3++; break;
                    case 4: n4++; break;
                    case 5: n5++; break;
                }
            }
            if (graficaClientes != null) graficaClientes.setDatos(n1, n2, n3, n4, n5);
        });
        db.collection("resenas").get().addOnSuccessListener(s -> {
            tvTotalResenas.setText(String.valueOf(s.size()));
            int r1 = 0, r2 = 0, r3 = 0, r4 = 0, r5 = 0;
            for (var doc : s.getDocuments()) {
                Long est = doc.getLong("estrellas");
                if (est == null) continue;
                switch (est.intValue()) {
                    case 1: r1++; break;
                    case 2: r2++; break;
                    case 3: r3++; break;
                    case 4: r4++; break;
                    case 5: r5++; break;
                }
            }
            if (graficaResenas != null) graficaResenas.setDatos(r1, r2, r3, r4, r5);
        });

        btnCerrarSesion.setOnClickListener(v ->
                new AlertDialog.Builder(requireContext())
                        .setTitle("Cerrar sesion")
                        .setMessage("Seguro que quieres salir?")
                        .setPositiveButton("Salir", (d, w) -> {
                            FirebaseAuth.getInstance().signOut();
                            Intent intent = new Intent(getActivity(), LoginActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                        })
                        .setNegativeButton("Cancelar", null)
                        .show()
        );

        return view;
    }

    // Navegar a otra pestaña desde el perfil
    private void navegarA(int tab) {
        if (getActivity() != null) {
            com.google.android.material.bottomnavigation.BottomNavigationView nav =
                    getActivity().findViewById(R.id.bottom_navigation);
            if (nav != null) {
                int[] items = {R.id.nav_reservas, R.id.nav_clientes, R.id.nav_resenas};
                if (tab < items.length) nav.setSelectedItemId(items[tab]);
            }
        }
    }

    private void abrirGaleria() {
        galeriaLauncher.launch(new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI));
    }

    private void abrirCamara() {
        camaraLauncher.launch(new Intent(MediaStore.ACTION_IMAGE_CAPTURE));
    }

    private void mostrarFotoGrande() {
        File file = new File(requireContext().getFilesDir(), FOTO_FILE);
        if (!file.exists()) return;
        Bitmap bmp = BitmapFactory.decodeFile(file.getAbsolutePath());
        ImageView iv = new ImageView(requireContext());
        iv.setImageBitmap(bmp);
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        new AlertDialog.Builder(requireContext()).setView(iv).setPositiveButton("Cerrar", null).show();
    }

    private void eliminarFoto() {
        File file = new File(requireContext().getFilesDir(), FOTO_FILE);
        if (file.exists()) file.delete();
        ivFotoPerfil.setVisibility(View.GONE);
        tvIniciales.setVisibility(View.VISIBLE);
        Toast.makeText(getContext(), "Foto eliminada", Toast.LENGTH_SHORT).show();
    }

    private void guardarFotoDesdeUri(Uri uri) {
        try {
            InputStream is = requireContext().getContentResolver().openInputStream(uri);
            guardarFotoDesdeBitmap(BitmapFactory.decodeStream(is));
        } catch (Exception e) {
            Toast.makeText(getContext(), "Error al cargar foto", Toast.LENGTH_SHORT).show();
        }
    }

    private void guardarFotoDesdeBitmap(Bitmap bmp) {
        try {
            Bitmap circular = recortarCircular(bmp);
            File file = new File(requireContext().getFilesDir(), FOTO_FILE);
            FileOutputStream fos = new FileOutputStream(file);
            circular.compress(Bitmap.CompressFormat.PNG, 100, fos);
            fos.close();
            cargarFotoGuardada();
            Toast.makeText(getContext(), "Foto actualizada", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(getContext(), "Error al guardar foto", Toast.LENGTH_SHORT).show();
        }
    }

    private Bitmap recortarCircular(Bitmap bmp) {
        int size = Math.min(bmp.getWidth(), bmp.getHeight());
        Bitmap output = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(output);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setShader(new BitmapShader(bmp, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
        canvas.drawCircle(size / 2f, size / 2f, size / 2f, paint);
        return output;
    }

    private void cargarFotoGuardada() {
        File file = new File(requireContext().getFilesDir(), FOTO_FILE);
        if (file.exists() && ivFotoPerfil != null && tvIniciales != null) {
            ivFotoPerfil.setImageBitmap(BitmapFactory.decodeFile(file.getAbsolutePath()));
            ivFotoPerfil.setVisibility(View.VISIBLE);
            tvIniciales.setVisibility(View.GONE);
        }
    }

    private void actualizarAvatar() {
        File file = new File(requireContext().getFilesDir(), FOTO_FILE);
        if (file.exists()) {
            ivFotoPerfil.setVisibility(View.VISIBLE);
            tvIniciales.setVisibility(View.GONE);
        } else {
            ivFotoPerfil.setVisibility(View.GONE);
            tvIniciales.setVisibility(View.VISIBLE);
        }
    }
}