package com.destintrainer.fragments;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatImageButton;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.destintrainer.MainActivity;
import com.destintrainer.R;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class NotificacionesFragment extends Fragment {

    private RecyclerView recyclerView;
    private NotifAdapter adapter;
    private List<String[]> lista = new ArrayList<>();
    private FirebaseFirestore db;
    private ListenerRegistration listener;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_notificaciones, container, false);
        db = FirebaseFirestore.getInstance();

        recyclerView = view.findViewById(R.id.recyclerNotificaciones);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new NotifAdapter(lista, db, this);
        recyclerView.setAdapter(adapter);

        cargar();
        return view;
    }

    private void cargar() {
        listener = db.collection("notificaciones")
                .orderBy("creadoEn", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshots, error) -> {
                    if (snapshots == null) return;
                    lista.clear();
                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM HH:mm", Locale.getDefault());
                    sdf.setTimeZone(TimeZone.getTimeZone("Europe/Madrid"));

                    for (var doc : snapshots.getDocuments()) {
                        String tipo  = doc.getString("tipo") != null ? doc.getString("tipo") : "aviso";
                        String texto = doc.getString("texto") != null ? doc.getString("texto") : "";
                        String hora  = "";
                        Timestamp ts = doc.getTimestamp("creadoEn");
                        if (ts != null) hora = sdf.format(ts.toDate());

                        lista.add(new String[]{tipo, texto, hora, doc.getId()});

                        if (Boolean.FALSE.equals(doc.getBoolean("leida"))) {
                            doc.getReference().update("leida", true);
                        }
                    }
                    adapter.notifyDataSetChanged();
                });
    }

    // Navegar a Reservas desde MainActivity
    void navegarAReservas() {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).navegarATab(R.id.nav_reservas);
        }
    }

    // Abrir app de correo
    void abrirCorreo() {
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_APP_EMAIL);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(getContext(), "No se encontró app de correo", Toast.LENGTH_SHORT).show();
        }
    }

    @Override public void onDestroyView() {
        super.onDestroyView();
        if (listener != null) listener.remove();
    }

    static class NotifAdapter extends RecyclerView.Adapter<NotifAdapter.VH> {
        private final List<String[]> lista;
        private final FirebaseFirestore db;
        private final NotificacionesFragment fragment;

        NotifAdapter(List<String[]> lista, FirebaseFirestore db, NotificacionesFragment fragment) {
            this.lista    = lista;
            this.db       = db;
            this.fragment = fragment;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_notificacion, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            String[] n    = lista.get(position);
            String tipo   = n[0];
            String icono  = tipo.equals("reserva")  ? "📋" :
                    tipo.equals("resena")   ? "⭐" :
                            tipo.equals("contacto") ? "✉️" : "🔔";
            h.tvTexto.setText(icono + " " + n[1]);
            h.tvHora.setText(n[2]);

            // Click en la card → acción según tipo
            h.itemView.setOnClickListener(v -> {
                if (tipo.equals("reserva")) {
                    fragment.navegarAReservas();
                } else if (tipo.equals("contacto")) {
                    fragment.abrirCorreo();
                }
            });

            //Eliminar
            h.btnEliminar.setOnClickListener(v ->
                    new AlertDialog.Builder(v.getContext())
                            .setTitle("Eliminar notificacion")
                            .setMessage("Seguro que quieres eliminarla?")
                            .setPositiveButton("Eliminar", (d, w) ->
                                    db.collection("notificaciones").document(n[3]).delete()
                                            .addOnSuccessListener(r ->
                                                    Toast.makeText(v.getContext(), "Eliminada", Toast.LENGTH_SHORT).show()))
                            .setNegativeButton("Cancelar", null)
                            .show()
            );
        }

        @Override public int getItemCount() { return lista.size(); }

        static class VH extends RecyclerView.ViewHolder {
            TextView tvTexto, tvHora;
            AppCompatImageButton btnEliminar;

            VH(View v) {
                super(v);
                tvTexto     = v.findViewById(R.id.tvTexto);
                tvHora      = v.findViewById(R.id.tvHora);
                btnEliminar = v.findViewById(R.id.btnEliminar);
            }
        }
    }
}