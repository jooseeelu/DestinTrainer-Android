package com.destintrainer.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.destintrainer.R;
import com.destintrainer.models.Resena;

import java.util.List;

public class ResenasAdapter extends RecyclerView.Adapter<ResenasAdapter.ViewHolder> {

    public interface OnResenaActionListener {
        void onAprobar(Resena resena);
        void onRechazar(Resena resena);
        void onEliminar(Resena resena);
    }

    private final List<Resena> lista;
    private final OnResenaActionListener listener;

    public ResenasAdapter(List<Resena> lista, OnResenaActionListener listener) {
        this.lista = lista;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_resena, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Resena r = lista.get(position);

        holder.tvNombre.setText(r.getNombre());
        holder.tvTexto.setText(r.getTexto());
        holder.tvEstado.setText(r.getEstado().toUpperCase());
        holder.tvHora.setText(r.getHora());

        StringBuilder estrellas = new StringBuilder();
        for (int i = 0; i < r.getEstrellas(); i++) estrellas.append("★");
        for (int i = (int) r.getEstrellas(); i < 5; i++) estrellas.append("☆");
        holder.tvEstrellas.setText(estrellas.toString());

        switch (r.getEstado()) {
            case "aprobada":
                holder.tvEstado.setTextColor(Color.parseColor("#4CAF50"));
                break;
            case "rechazada":
                holder.tvEstado.setTextColor(Color.parseColor("#F44336"));
                break;
            default:
                holder.tvEstado.setTextColor(Color.parseColor("#C9A84C"));
                break;
        }

        holder.btnAprobar.setOnClickListener(v -> listener.onAprobar(r));
        holder.btnRechazar.setOnClickListener(v -> listener.onRechazar(r));
        holder.btnEliminar.setOnClickListener(v -> listener.onEliminar(r));
    }

    @Override
    public int getItemCount() { return lista.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvTexto, tvEstrellas, tvEstado, tvHora;
        Button btnAprobar, btnRechazar, btnEliminar;

        ViewHolder(View view) {
            super(view);
            tvNombre = view.findViewById(R.id.tvNombre);
            tvTexto = view.findViewById(R.id.tvTexto);
            tvEstrellas = view.findViewById(R.id.tvEstrellas);
            tvEstado = view.findViewById(R.id.tvEstado);
            tvHora = view.findViewById(R.id.tvHora);
            btnAprobar = view.findViewById(R.id.btnAprobar);
            btnRechazar = view.findViewById(R.id.btnRechazar);
            btnEliminar = view.findViewById(R.id.btnEliminar);
        }
    }
}
