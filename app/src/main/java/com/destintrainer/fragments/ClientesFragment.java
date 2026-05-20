package com.destintrainer.fragments;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListPopupWindow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.destintrainer.R;
import com.destintrainer.adapters.ClientesAdapter;
import com.destintrainer.models.Cliente;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClientesFragment extends Fragment implements ClientesAdapter.OnClienteActionListener {

    private RecyclerView recyclerView;
    private ClientesAdapter adapter;
    private List<Cliente> listaClientes = new ArrayList<>();
    private FirebaseFirestore db;
    private ListenerRegistration listener;
    private TextView tvFiltroNivel;

    private final String[] nivelesLabel = {"Todos los niveles", "★ Nivel 1", "★★ Nivel 2",
            "★★★ Nivel 3", "★★★★ Nivel 4", "★★★★★ Nivel 5"};

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_clientes, container, false);
        db = FirebaseFirestore.getInstance();

        recyclerView = view.findViewById(R.id.recyclerClientes);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ClientesAdapter(listaClientes, this);
        recyclerView.setAdapter(adapter);

        tvFiltroNivel = view.findViewById(R.id.tvFiltroNivel);
        LinearLayout rowNivel = (LinearLayout) tvFiltroNivel.getParent();
        rowNivel.setOnClickListener(v -> {
            ListPopupWindow popup = new ListPopupWindow(requireContext());
            ArrayAdapter<String> spinAdapter = new ArrayAdapter<>(requireContext(),
                    R.layout.spinner_item, nivelesLabel);
            popup.setAdapter(spinAdapter);
            popup.setAnchorView(rowNivel);
            popup.setWidth(rowNivel.getWidth());
            popup.setModal(true);
            popup.setBackgroundDrawable(requireContext().getDrawable(R.drawable.bg_stat_card));
            popup.setOnItemClickListener((parent, vv, pos, id) -> {
                tvFiltroNivel.setText(nivelesLabel[pos]);
                adapter.setFiltroNivel(pos);
                popup.dismiss();
            });
            popup.show();
        });

        EditText etBuscar = view.findViewById(R.id.etBuscarCliente);
        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int i, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int i, int b, int c) {
                adapter.setBusqueda(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        FloatingActionButton fab = view.findViewById(R.id.fabNuevoCliente);
        fab.setOnClickListener(v -> mostrarFormulario(null));

        cargarClientes();
        return view;
    }

    private void mostrarFormulario(@Nullable Cliente clienteEditar) {
        boolean esEdicion = clienteEditar != null;
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View sheetView = LayoutInflater.from(getContext())
                .inflate(R.layout.bottom_sheet_nuevo_cliente, null);
        dialog.setContentView(sheetView);

        TextView tvTitulo = sheetView.findViewById(R.id.tvTituloSheet);
        tvTitulo.setText(esEdicion ? "Editar cliente" : "Nuevo cliente");

        EditText etNombre   = sheetView.findViewById(R.id.etNombre);
        EditText etEmail    = sheetView.findViewById(R.id.etEmail);
        EditText etTelefono = sheetView.findViewById(R.id.etTelefono);
        EditText etNivel    = sheetView.findViewById(R.id.etNivel);
        EditText etSesiones = sheetView.findViewById(R.id.etSesiones);
        Button btnGuardar   = sheetView.findViewById(R.id.btnGuardar);
        Button btnCancelar  = sheetView.findViewById(R.id.btnCancelarSheet);

        TextView[] estrellas = {
                sheetView.findViewById(R.id.star1), sheetView.findViewById(R.id.star2),
                sheetView.findViewById(R.id.star3), sheetView.findViewById(R.id.star4),
                sheetView.findViewById(R.id.star5)
        };

        int[] nivelActual = {1};

        Runnable actualizarEstrellas = () -> {
            for (int i = 0; i < 5; i++) {
                estrellas[i].setTextColor(i < nivelActual[0]
                        ? Color.parseColor("#C9A84C") : Color.parseColor("#444444"));
            }
            etNivel.setText(String.valueOf(nivelActual[0]));
        };

        for (int i = 0; i < 5; i++) {
            final int nivel = i + 1;
            estrellas[i].setOnClickListener(v -> { nivelActual[0] = nivel; actualizarEstrellas.run(); });
        }

        if (esEdicion) {
            etNombre.setText(clienteEditar.getNombre());
            etEmail.setText(clienteEditar.getEmail());
            etTelefono.setText(clienteEditar.getTelefono());
            nivelActual[0] = (int) clienteEditar.getNivel();
            etSesiones.setText(String.valueOf(clienteEditar.getTotalSesiones()));
            btnGuardar.setText("Guardar cambios");
        }

        actualizarEstrellas.run();

        btnCancelar.setOnClickListener(v -> dialog.dismiss());
        btnGuardar.setOnClickListener(v -> {
            String nombre = etNombre.getText().toString().trim();
            if (nombre.isEmpty()) {
                Toast.makeText(getContext(), "El nombre es obligatorio", Toast.LENGTH_SHORT).show();
                return;
            }
            long sesiones = 0;
            try { sesiones = Long.parseLong(etSesiones.getText().toString().trim()); } catch (Exception ignored) {}

            Map<String, Object> datos = new HashMap<>();
            datos.put("nombre", nombre);
            datos.put("email", etEmail.getText().toString().trim());
            datos.put("telefono", etTelefono.getText().toString().trim());
            datos.put("nivel", (long) nivelActual[0]);
            datos.put("totalSesiones", sesiones);

            if (esEdicion) {
                db.collection("clientes").document(clienteEditar.getId()).update(datos)
                        .addOnSuccessListener(r -> { Toast.makeText(getContext(), "Cliente actualizado", Toast.LENGTH_SHORT).show(); dialog.dismiss(); });
            } else {
                String id = nombre.replaceAll("[^a-zA-Z0-9]", "_") + "_" + System.currentTimeMillis();
                db.collection("clientes").document(id).set(datos)
                        .addOnSuccessListener(r -> { Toast.makeText(getContext(), "Cliente añadido", Toast.LENGTH_SHORT).show(); dialog.dismiss(); });
            }
        });
        dialog.show();
    }

    private void cargarClientes() {
        listener = db.collection("clientes").orderBy("nombre")
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null || snapshots == null) return;
                    listaClientes.clear();
                    for (var doc : snapshots.getDocuments()) {
                        Long nivel = doc.getLong("nivel");
                        Long sesiones = doc.getLong("totalSesiones");
                        listaClientes.add(new Cliente(doc.getId(), doc.getString("nombre"),
                                doc.getString("email"), doc.getString("telefono"),
                                sesiones != null ? sesiones : 0, nivel != null ? nivel : 1));
                    }
                    adapter.actualizarDatos();
                });
    }

    @Override public void onLlamar(Cliente c) {
        String tel = c.getTelefono().replaceAll("[^0-9+]", "");
        if (tel.isEmpty()) { Toast.makeText(getContext(), "Sin telefono", Toast.LENGTH_SHORT).show(); return; }
        startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + tel)));
    }

    @Override public void onWhatsApp(Cliente c) {
        String tel = c.getTelefono().replaceAll("[^0-9]", "");
        if (tel.isEmpty()) { Toast.makeText(getContext(), "Sin telefono", Toast.LENGTH_SHORT).show(); return; }
        if (!tel.startsWith("34")) tel = "34" + tel;
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/" + tel)));
    }

    @Override public void onEditar(Cliente c) { mostrarFormulario(c); }

    @Override public void onEliminar(Cliente c) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Eliminar cliente")
                .setMessage("Seguro que quieres eliminar a " + c.getNombre() + "?")
                .setPositiveButton("Eliminar", (d, w) ->
                        db.collection("clientes").document(c.getId()).delete()
                                .addOnSuccessListener(v ->
                                        Toast.makeText(getContext(), "Eliminado", Toast.LENGTH_SHORT).show()))
                .setNegativeButton("Cancelar", null).show();
    }

    @Override public void onSumarSesion(Cliente c) {
        long nuevas = c.getTotalSesiones() + 1;
        db.collection("clientes").document(c.getId()).update("totalSesiones", nuevas)
                .addOnSuccessListener(v ->
                        Toast.makeText(getContext(), "+" + nuevas + " sesiones", Toast.LENGTH_SHORT).show());
    }

    @Override public void onHistorial(Cliente c) {
        //Buscar reservas de este cliente por nombre
        db.collection("reservas")
                .whereEqualTo("nombre", c.getNombre())
                .get()
                .addOnSuccessListener(snap -> {
                    if (snap.isEmpty()) {
                        new AlertDialog.Builder(requireContext())
                                .setTitle("Historial de " + c.getNombre())
                                .setMessage("No hay reservas registradas para este cliente.")
                                .setPositiveButton("Cerrar", null)
                                .show();
                        return;
                    }

                    StringBuilder sb = new StringBuilder();
                    for (var doc : snap.getDocuments()) {
                        String fecha   = doc.getString("fecha") != null ? doc.getString("fecha") : "";
                        String servicio = doc.getString("servicio") != null ? doc.getString("servicio") : "";
                        String estado  = doc.getString("estado") != null ? doc.getString("estado") : "";
                        sb.append("• ").append(fecha).append(" — ").append(servicio)
                                .append(" [").append(estado.toUpperCase()).append("]\n");
                    }

                    new AlertDialog.Builder(requireContext())
                            .setTitle("Historial de " + c.getNombre())
                            .setMessage(sb.toString())
                            .setPositiveButton("Cerrar", null)
                            .show();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(), "Error al cargar historial", Toast.LENGTH_SHORT).show());
    }

    @Override public void onDestroyView() {
        super.onDestroyView();
        if (listener != null) listener.remove();
    }
}