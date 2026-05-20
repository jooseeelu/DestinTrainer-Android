package com.destintrainer.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListPopupWindow;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageButton;
import androidx.recyclerview.widget.RecyclerView;

import com.destintrainer.R;
import com.destintrainer.models.Reserva;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReservasAdapter extends RecyclerView.Adapter<ReservasAdapter.ViewHolder> {

    public interface OnReservaActionListener {
        void onCambiarEstado(Reserva reserva, String nuevoEstado);
        void onWhatsApp(Reserva reserva);
        void onEliminar(Reserva reserva);
        void onLlamar(Reserva reserva);
    }

    private final List<Reserva> listaCompleta;
    private List<Reserva> listaFiltrada;
    private final OnReservaActionListener listener;
    private String filtroActual = "todas";
    private boolean ordenPorFecha = false;
    private String busqueda = "";
    private String filtroFecha = null;

    private final String[] estadosLabel = {"Pendiente", "Confirmada", "Cancelada", "Completada"};
    private final String[] estadosValor = {"pendiente", "confirmada", "cancelada", "completada"};

    // Mapeo de valores cortos (web) a nombres completos
    private static final Map<String, String> SERVICIOS_MAP = new HashMap<>();
    static {
        SERVICIOS_MAP.put("campo", "Trabajo en campo");
        SERVICIOS_MAP.put("gimnasio", "Entrenamiento en gimnasio");
        SERVICIOS_MAP.put("domicilio", "Entrenamiento a domicilio");
        SERVICIOS_MAP.put("planificacion", "Planificación y seguimiento");
        SERVICIOS_MAP.put("recuperacion", "Recuperación post-partido");
    }

    public ReservasAdapter(List<Reserva> lista, OnReservaActionListener listener) {
        this.listaCompleta = lista;
        this.listaFiltrada = new ArrayList<>(lista);
        this.listener = listener;
    }

    public void setFiltro(String filtro) { this.filtroActual = filtro; aplicarFiltro(); }
    public void setOrdenPorFecha(boolean porFecha) { this.ordenPorFecha = porFecha; aplicarFiltro(); }
    public void setBusqueda(String texto) { this.busqueda = texto.toLowerCase(); aplicarFiltro(); }
    public void setFiltroFecha(String fecha) { this.filtroFecha = fecha; aplicarFiltro(); }
    public void actualizarDatos() { aplicarFiltro(); }

    private void aplicarFiltro() {
        listaFiltrada = new ArrayList<>();
        for (Reserva r : listaCompleta) {
            boolean pasaEstado = filtroActual.equals("todas") || r.getEstado().equals(filtroActual);
            boolean pasaBusqueda = busqueda.isEmpty() || r.getNombre().toLowerCase().contains(busqueda);
            boolean pasaFecha = filtroFecha == null || r.getFecha().equals(filtroFecha);
            if (pasaEstado && pasaBusqueda && pasaFecha) listaFiltrada.add(r);
        }
        if (ordenPorFecha) {
            Collections.sort(listaFiltrada, (a, b) -> a.getFecha().compareTo(b.getFecha()));
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_reserva, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Reserva r = listaFiltrada.get(position);
        Context ctx = holder.itemView.getContext();

        holder.tvNombre.setText(r.getNombre());



        //Mapear servicio: valor corto → nombre completo
        String srv = r.getServicio();
        if (srv != null && !srv.isEmpty()) {
            String nombreCompleto = SERVICIOS_MAP.get(srv.toLowerCase());
            srv = nombreCompleto != null ? nombreCompleto :
                    srv.substring(0, 1).toUpperCase() + srv.substring(1);
        }
        holder.tvServicio.setText(srv);

        // Fecha en formato dd/MM/yyyy
        String fechaMostrar = r.getFecha();
        try {
            java.time.LocalDate ld = java.time.LocalDate.parse(r.getFecha());
            fechaMostrar = ld.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        } catch (Exception ignored) {}
        holder.tvFecha.setText(fechaMostrar + " - " + r.getDisponibilidad());

        holder.tvTelefono.setText(r.getTelefono());
        holder.tvMensaje.setText(r.getMensaje().isEmpty() ? "" : "\"" + r.getMensaje() + "\"");
        holder.tvEstado.setText(r.getEstado().toUpperCase());
        holder.tvHora.setText(r.getHora());

        switch (r.getEstado()) {
            case "confirmada":
                holder.tvEstado.setBackgroundColor(Color.parseColor("#1a472a"));
                holder.tvEstado.setTextColor(Color.parseColor("#4CAF50"));
                break;
            case "cancelada":
                holder.tvEstado.setBackgroundColor(Color.parseColor("#4a1515"));
                holder.tvEstado.setTextColor(Color.parseColor("#F44336"));
                break;
            case "completada":
                holder.tvEstado.setBackgroundColor(Color.parseColor("#1a2a47"));
                holder.tvEstado.setTextColor(Color.parseColor("#64B5F6"));
                break;
            default:
                holder.tvEstado.setBackgroundColor(Color.parseColor("#3d2e00"));
                holder.tvEstado.setTextColor(Color.parseColor("#C9A84C"));
                break;
        }

        // Pulsar largo → menú cambiar estado
        holder.itemView.setOnLongClickListener(v -> {
            mostrarMenuEstado(ctx, holder.tvEstado, r);
            return true;
        });

        // Pulsar badge estado → mismo menú
        holder.tvEstado.setOnClickListener(v -> mostrarMenuEstado(ctx, holder.tvEstado, r));

        holder.btnWhatsApp.setOnClickListener(v -> listener.onWhatsApp(r));
        holder.btnEliminar.setOnClickListener(v -> listener.onEliminar(r));
        holder.btnLlamar.setOnClickListener(v -> listener.onLlamar(r));
    }

    private void mostrarMenuEstado(Context ctx, View anchor, Reserva r) {
        ListPopupWindow popup = new ListPopupWindow(ctx);
        popup.setAdapter(new ArrayAdapter<>(ctx, R.layout.spinner_item, estadosLabel));
        popup.setAnchorView(anchor);
        popup.setWidth(350);
        popup.setModal(true);
        popup.setBackgroundDrawable(ctx.getDrawable(R.drawable.bg_stat_card));
        popup.setOnItemClickListener((parent, view, pos, id) -> {
            listener.onCambiarEstado(r, estadosValor[pos]);
            popup.dismiss();
        });
        popup.show();
    }

    @Override
    public int getItemCount() { return listaFiltrada.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvServicio, tvFecha, tvTelefono, tvEstado, tvHora, tvMensaje;
        AppCompatImageButton btnWhatsApp, btnEliminar, btnLlamar;

        ViewHolder(View view) {
            super(view);
            tvNombre    = view.findViewById(R.id.tvNombre);
            tvServicio  = view.findViewById(R.id.tvServicio);
            tvFecha     = view.findViewById(R.id.tvFecha);
            tvTelefono  = view.findViewById(R.id.tvTelefono);
            tvMensaje   = view.findViewById(R.id.tvMensaje);
            tvEstado    = view.findViewById(R.id.tvEstado);
            tvHora      = view.findViewById(R.id.tvHora);
            btnWhatsApp = view.findViewById(R.id.btnWhatsApp);
            btnEliminar = view.findViewById(R.id.btnEliminar);
            btnLlamar   = view.findViewById(R.id.btnLlamar);
        }
    }
}