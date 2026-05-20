package com.destintrainer.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.destintrainer.R;
import com.destintrainer.adapters.ResenasAdapter;
import com.destintrainer.models.Resena;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ResenasFragment extends Fragment implements ResenasAdapter.OnResenaActionListener {

    private RecyclerView recyclerView;
    private ResenasAdapter adapter;
    private List<Resena> listaResenas = new ArrayList<>();
    private FirebaseFirestore db;
    private ListenerRegistration listener;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_resenas, container, false);
        db = FirebaseFirestore.getInstance();

        recyclerView = view.findViewById(R.id.recyclerResenas);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ResenasAdapter(listaResenas, this);
        recyclerView.setAdapter(adapter);

        cargarResenas();
        return view;
    }

    private void cargarResenas() {
        listener = db.collection("resenas")
                .orderBy("creadoEn", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null || snapshots == null) return;

                    listaResenas.clear();
                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM HH:mm", Locale.getDefault());
                    sdf.setTimeZone(java.util.TimeZone.getTimeZone("Europe/Madrid"));

                    for (var doc : snapshots.getDocuments()) {
                        Long estrellas = doc.getLong("estrellas");
                        String hora = "";
                        Timestamp ts = doc.getTimestamp("creadoEn");
                        if (ts != null) hora = sdf.format(ts.toDate());

                        Resena r = new Resena(
                                doc.getId(),
                                doc.getString("nombre"),
                                estrellas != null ? estrellas : 5,
                                doc.getString("texto"),
                                doc.getString("estado"),
                                hora
                        );
                        listaResenas.add(r);
                    }
                    adapter.notifyDataSetChanged();
                });
    }

    @Override public void onAprobar(Resena r) {
        db.collection("resenas").document(r.getId()).update("estado", "aprobada")
                .addOnSuccessListener(v -> Toast.makeText(getContext(), "✅ Aprobada", Toast.LENGTH_SHORT).show());
    }

    @Override public void onRechazar(Resena r) {
        db.collection("resenas").document(r.getId()).update("estado", "rechazada")
                .addOnSuccessListener(v -> Toast.makeText(getContext(), "❌ Rechazada", Toast.LENGTH_SHORT).show());
    }

    @Override public void onEliminar(Resena r) {
        db.collection("resenas").document(r.getId()).delete()
                .addOnSuccessListener(v -> Toast.makeText(getContext(), "🗑️ Eliminada", Toast.LENGTH_SHORT).show());
    }

    @Override public void onDestroyView() {
        super.onDestroyView();
        if (listener != null) listener.remove();
    }
}
