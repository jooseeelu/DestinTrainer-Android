package com.destintrainer.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageButton;
import androidx.recyclerview.widget.RecyclerView;

import com.destintrainer.R;
import com.destintrainer.models.Cliente;

import java.util.ArrayList;
import java.util.List;

public class ClientesAdapter extends RecyclerView.Adapter<ClientesAdapter.ViewHolder> {

    public interface OnClienteActionListener {
        void onWhatsApp(Cliente cliente);
        void onEditar(Cliente cliente);
        void onEliminar(Cliente cliente);
        void onSumarSesion(Cliente cliente);
        void onLlamar(Cliente cliente);
        void onHistorial(Cliente cliente);
    }

    private final List<Cliente> listaCompleta;
    private List<Cliente> listaFiltrada;
    private final OnClienteActionListener listener;
    private int filtroNivel = 0;
    private String busqueda = "";

    public ClientesAdapter(List<Cliente> lista, OnClienteActionListener listener) {
        this.listaCompleta = lista;
        this.listaFiltrada = new ArrayList<>(lista);
        this.listener = listener;
    }

    public void setFiltroNivel(int nivel) {
        this.filtroNivel = nivel; aplicarFiltro(); }
    public void setBusqueda(String texto) {
        this.busqueda = texto.toLowerCase(); aplicarFiltro(); }
    public void actualizarDatos() {
        aplicarFiltro(); }

    private void aplicarFiltro() {
        listaFiltrada = new ArrayList<>();
        for (Cliente c : listaCompleta) {
            boolean pasaNivel = filtroNivel == 0 || c.getNivel() == filtroNivel;
            boolean pasaBusqueda = busqueda.isEmpty() || c.getNombre().toLowerCase().contains(busqueda);
            if (pasaNivel && pasaBusqueda) listaFiltrada.add(c);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cliente, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Cliente c = listaFiltrada.get(position);

        holder.tvNombre.setText(c.getNombre());
        holder.tvEmail.setText(c.getEmail().isEmpty() ? "Sin email" : c.getEmail());
        holder.tvTelefono.setText(c.getTelefono().isEmpty() ? "Sin telefono" : c.getTelefono());
        holder.tvSesiones.setText("Sesiones: " + c.getTotalSesiones());

        StringBuilder estrellas = new StringBuilder();
        for (int i = 0; i < c.getNivel(); i++) estrellas.append("★");
        for (int i = (int) c.getNivel(); i < 5; i++) estrellas.append("☆");
        holder.tvNivel.setText(estrellas.toString());

        holder.btnWhatsApp.setOnClickListener(v -> listener.onWhatsApp(c));
        holder.btnEditar.setOnClickListener(v -> listener.onEditar(c));
        holder.btnEliminar.setOnClickListener(v -> listener.onEliminar(c));
        holder.btnSumarSesion.setOnClickListener(v -> listener.onSumarSesion(c));
        holder.btnLlamar.setOnClickListener(v -> listener.onLlamar(c));

        //Click en la card completa → historial de reservas
        holder.itemView.setOnClickListener(v -> listener.onHistorial(c));
    }

    @Override
    public int getItemCount() { return listaFiltrada.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvEmail, tvTelefono, tvSesiones, tvNivel;
        AppCompatImageButton btnWhatsApp, btnLlamar;
        AppCompatImageButton btnEditar, btnEliminar;
        Button btnSumarSesion;

        ViewHolder(View view) {
            super(view);
            tvNombre       = view.findViewById(R.id.tvNombre);
            tvEmail        = view.findViewById(R.id.tvEmail);
            tvTelefono     = view.findViewById(R.id.tvTelefono);
            tvSesiones     = view.findViewById(R.id.tvSesiones);
            tvNivel        = view.findViewById(R.id.tvNivel);
            btnWhatsApp    = view.findViewById(R.id.btnWhatsApp);
            btnLlamar      = view.findViewById(R.id.btnLlamar);
            btnEditar      = view.findViewById(R.id.btnEditar);
            btnEliminar    = view.findViewById(R.id.btnEliminar);
            btnSumarSesion = view.findViewById(R.id.btnSumarSesion);
        }
    }
}