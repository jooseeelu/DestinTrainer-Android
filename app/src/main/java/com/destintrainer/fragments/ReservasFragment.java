package com.destintrainer.fragments;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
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
import com.destintrainer.adapters.ReservasAdapter;
import com.destintrainer.models.Reserva;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.SetOptions;
import com.kizitonwose.calendar.core.CalendarDay;
import com.kizitonwose.calendar.core.CalendarMonth;
import com.kizitonwose.calendar.core.DayPosition;
import com.kizitonwose.calendar.view.CalendarView;
import com.kizitonwose.calendar.view.MonthDayBinder;
import com.kizitonwose.calendar.view.MonthHeaderFooterBinder;
import com.kizitonwose.calendar.view.ViewContainer;

import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

public class ReservasFragment extends Fragment implements ReservasAdapter.OnReservaActionListener {

    private RecyclerView recyclerView;
    private ReservasAdapter adapter;
    private List<Reserva> listaReservas = new ArrayList<>();
    private FirebaseFirestore db;
    private ListenerRegistration listener;
    private TextView tvFiltroEstado, tvFiltroOrden;
    private CalendarView calendarView;
    private boolean modoCalendario = false;
    private LocalDate diaSeleccionado = null;

    private final String[] estadosLabel = {"Todas las reservas", "Pendientes", "Confirmadas", "Canceladas", "Completadas"};
    private final String[] estadosFiltro = {"todas", "pendiente", "confirmada", "cancelada", "completada"};
    private final String[] vistasLabel = {"Lista: Recientes primero", "Lista: Por fecha entreno", "Calendario"};

    private final String[] serviciosLabel = {
            "Trabajo en campo", "Entrenamiento en gimnasio", "Entrenamiento a domicilio",
            "Planificación y seguimiento", "Recuperación post-partido"
    };

    private final String[] franjasLabel = {
            "09:00-10:00", "10:00-11:00", "11:00-12:00", "12:00-13:00",
            "16:00-17:00", "17:00-18:00", "18:00-19:00", "19:00-20:00"
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_reservas, container, false);
        db = FirebaseFirestore.getInstance();

        recyclerView  = view.findViewById(R.id.recyclerReservas);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ReservasAdapter(listaReservas, this);
        recyclerView.setAdapter(adapter);

        calendarView   = view.findViewById(R.id.calendarView);
        tvFiltroEstado = view.findViewById(R.id.tvFiltroEstado);
        tvFiltroOrden  = view.findViewById(R.id.tvFiltroOrden);

        EditText etBuscar = view.findViewById(R.id.etBuscarReserva);
        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int i, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int i, int b, int c) { adapter.setBusqueda(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });

        LinearLayout rowEstado = (LinearLayout) tvFiltroEstado.getParent();
        rowEstado.setOnClickListener(v -> mostrarDropdown(rowEstado, estadosLabel, pos -> {
            tvFiltroEstado.setText(estadosLabel[pos]);
            adapter.setFiltro(estadosFiltro[pos]);
        }));

        LinearLayout rowOrden = (LinearLayout) tvFiltroOrden.getParent();
        rowOrden.setOnClickListener(v -> mostrarDropdown(rowOrden, vistasLabel, pos -> {
            tvFiltroOrden.setText(vistasLabel[pos]);
            if (pos == 2) {
                modoCalendario = true;
                diaSeleccionado = null;
                adapter.setFiltroFecha(null);
                calendarView.setVisibility(View.VISIBLE);
                configurarCalendario();
            } else {
                modoCalendario = false;
                diaSeleccionado = null;
                adapter.setFiltroFecha(null);
                calendarView.setVisibility(View.GONE);
                adapter.setOrdenPorFecha(pos == 1);
            }
        }));

        FloatingActionButton fab = view.findViewById(R.id.fabNuevaReserva);
        fab.setOnClickListener(v -> mostrarFormularioNuevaReserva());

        cargarReservas();
        return view;
    }

    private void configurarCalendario() {
        YearMonth mesActual = YearMonth.now();
        calendarView.setup(mesActual.minusMonths(6), mesActual.plusMonths(12), DayOfWeek.MONDAY);
        calendarView.scrollToMonth(mesActual);

        calendarView.setDayBinder(new MonthDayBinder<DayViewContainer>() {
            @NonNull @Override public DayViewContainer create(@NonNull View view) { return new DayViewContainer(view); }
            @Override public void bind(@NonNull DayViewContainer container, @NonNull CalendarDay day) {
                container.tvDia.setText(String.valueOf(day.getDate().getDayOfMonth()));
                container.viewPunto.setVisibility(View.GONE);
                if (day.getPosition() == DayPosition.MonthDate) {
                    container.tvDia.setTextColor(Color.parseColor("#f5f5f5"));
                    String fechaStr = day.getDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                    for (Reserva r : listaReservas) {
                        if (r.getFecha().equals(fechaStr)) { container.viewPunto.setVisibility(View.VISIBLE); break; }
                    }
                    if (day.getDate().equals(diaSeleccionado)) {
                        container.tvDia.setBackgroundColor(Color.parseColor("#C9A84C"));
                        container.tvDia.setTextColor(Color.BLACK);
                        container.tvDia.setTypeface(null, Typeface.BOLD);
                    } else {
                        container.tvDia.setBackgroundColor(Color.TRANSPARENT);
                        container.tvDia.setTypeface(null, Typeface.NORMAL);
                    }
                    container.tvDia.setOnClickListener(v -> {
                        diaSeleccionado = day.getDate();
                        adapter.setFiltroFecha(day.getDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                        calendarView.notifyCalendarChanged();
                        calendarView.setVisibility(View.GONE);
                        modoCalendario = false;
                        tvFiltroOrden.setText("Vista: Lista recientes");
                    });
                } else {
                    container.tvDia.setTextColor(Color.parseColor("#444444"));
                    container.tvDia.setOnClickListener(null);
                }
            }
        });

        calendarView.setMonthHeaderBinder(new MonthHeaderFooterBinder<MonthHeaderContainer>() {
            @NonNull @Override public MonthHeaderContainer create(@NonNull View view) { return new MonthHeaderContainer(view); }
            @Override public void bind(@NonNull MonthHeaderContainer container, @NonNull CalendarMonth month) {
                String mes = month.getYearMonth().format(DateTimeFormatter.ofPattern("MMMM yyyy", new Locale("es")));
                container.tvMesAnio.setText(mes.substring(0, 1).toUpperCase() + mes.substring(1));
                container.tvAnterior.setOnClickListener(v -> calendarView.smoothScrollToMonth(month.getYearMonth().minusMonths(1)));
                container.tvSiguiente.setOnClickListener(v -> calendarView.smoothScrollToMonth(month.getYearMonth().plusMonths(1)));
            }
        });
    }

    static class DayViewContainer extends ViewContainer {
        TextView tvDia; View viewPunto;
        DayViewContainer(@NonNull View view) { super(view); tvDia = view.findViewById(R.id.tvDia); viewPunto = view.findViewById(R.id.viewPunto); }
    }
    static class MonthHeaderContainer extends ViewContainer {
        TextView tvMesAnio, tvAnterior, tvSiguiente;
        MonthHeaderContainer(@NonNull View view) { super(view); tvMesAnio = view.findViewById(R.id.tvMesAnio); tvAnterior = view.findViewById(R.id.tvAnterior); tvSiguiente = view.findViewById(R.id.tvSiguiente); }
    }

    private void mostrarDropdown(View anchor, String[] opciones, OnOpcionSeleccionada callback) {
        ListPopupWindow popup = new ListPopupWindow(requireContext());
        popup.setAdapter(new ArrayAdapter<>(requireContext(), R.layout.spinner_item, opciones));
        popup.setAnchorView(anchor);
        popup.setWidth(anchor.getWidth());
        popup.setModal(true);
        popup.setBackgroundDrawable(requireContext().getDrawable(R.drawable.bg_stat_card));
        popup.setOnItemClickListener((parent, v, pos, id) -> { callback.onSeleccionada(pos); popup.dismiss(); });
        popup.show();
    }

    interface OnOpcionSeleccionada { void onSeleccionada(int pos); }

    private void mostrarFormularioNuevaReserva() {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View sheetView = LayoutInflater.from(getContext()).inflate(R.layout.bottom_sheet_nueva_reserva, null);
        dialog.setContentView(sheetView);

        EditText etNombre   = sheetView.findViewById(R.id.etNombre);
        EditText etEmail    = sheetView.findViewById(R.id.etEmail);
        EditText etTelefono = sheetView.findViewById(R.id.etTelefono);
        TextView etServicio = sheetView.findViewById(R.id.etServicio);
        TextView etFecha    = sheetView.findViewById(R.id.etFecha);
        TextView etFranja   = sheetView.findViewById(R.id.etFranja);
        Button btnGuardar   = sheetView.findViewById(R.id.btnGuardar);
        Button btnCancelar  = sheetView.findViewById(R.id.btnCancelarSheet);

        //Variables para guardar valores seleccionados
        final String[] servicioSeleccionado = {""};
        final String[] fechaSeleccionada = {""};
        final boolean[] franjasSeleccionadas = new boolean[franjasLabel.length];
        final String[] franjaTexto = {""};

        // Dropdown servicio
        LinearLayout rowServicio = (LinearLayout) etServicio.getParent();
        rowServicio.setOnClickListener(v -> {
            ListPopupWindow popup = new ListPopupWindow(requireContext());
            popup.setAdapter(new ArrayAdapter<>(requireContext(), R.layout.spinner_item, serviciosLabel));
            popup.setAnchorView(rowServicio);
            popup.setWidth(rowServicio.getWidth());
            popup.setModal(true);
            popup.setBackgroundDrawable(requireContext().getDrawable(R.drawable.bg_stat_card));
            popup.setOnItemClickListener((parent, v2, pos, id) -> {
                servicioSeleccionado[0] = serviciosLabel[pos];
                etServicio.setText(serviciosLabel[pos]);
                etServicio.setTextColor(Color.parseColor("#f5f5f5"));
                popup.dismiss();
            });
            popup.show();
        });

        //DatePicker fecha
        LinearLayout rowFecha = (LinearLayout) etFecha.getParent();
        rowFecha.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            DatePickerDialog dp = new DatePickerDialog(requireContext(),
                    (view, year, month, day) -> {
                        String fecha = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, day);
                        String fechaMostrar = String.format(Locale.getDefault(), "%02d/%02d/%04d", day, month + 1, year);
                        fechaSeleccionada[0] = fecha;
                        etFecha.setText(fechaMostrar);
                        etFecha.setTextColor(Color.parseColor("#f5f5f5"));
                    },
                    cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
            dp.getDatePicker().setMinDate(System.currentTimeMillis());
            dp.show();
        });

        // Dropdown franjas
// Franjas con checkboxes múltiples
        LinearLayout rowFranja = (LinearLayout) etFranja.getParent();
        rowFranja.setOnClickListener(v -> {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Selecciona franjas horarias")
                    .setMultiChoiceItems(franjasLabel, franjasSeleccionadas, (d, which, isChecked) -> {
                        franjasSeleccionadas[which] = isChecked;
                    })
                    .setPositiveButton("Aceptar", (d, w) -> {
                        StringBuilder sb = new StringBuilder();
                        for (int i = 0; i < franjasLabel.length; i++) {
                            if (franjasSeleccionadas[i]) {
                                if (sb.length() > 0) sb.append(", ");
                                sb.append(franjasLabel[i]);
                            }
                        }
                        franjaTexto[0] = sb.toString();
                        etFranja.setText(franjaTexto[0].isEmpty() ? "Seleccionar franja..." : franjaTexto[0]);
                        etFranja.setTextColor(franjaTexto[0].isEmpty()
                                ? Color.parseColor("#888888")
                                : Color.parseColor("#f5f5f5"));
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });

        btnCancelar.setOnClickListener(v -> dialog.dismiss());
        btnGuardar.setOnClickListener(v -> {
            String nombre = etNombre.getText().toString().trim();
            String tel    = etTelefono.getText().toString().trim();
            if (nombre.isEmpty() || tel.isEmpty()) {
                Toast.makeText(getContext(), "Nombre y telefono son obligatorios", Toast.LENGTH_SHORT).show();
                return;
            }
            Map<String, Object> reserva = new HashMap<>();
            reserva.put("nombre", nombre);
            reserva.put("email", etEmail.getText().toString().trim());
            reserva.put("telefono", tel);
            reserva.put("servicio", servicioSeleccionado[0]);
            reserva.put("fecha", fechaSeleccionada[0]);
            reserva.put("disponibilidad", franjaTexto[0]);
            reserva.put("estado", "pendiente");
            reserva.put("mensaje", "");
            reserva.put("creadoEn", Timestamp.now());
            db.collection("reservas").add(reserva).addOnSuccessListener(ref -> {
                Toast.makeText(getContext(), "Reserva añadida", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            });
        });
        dialog.show();
    }

    private void cargarReservas() {
        listener = db.collection("reservas").orderBy("creadoEn", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null || snapshots == null) return;
                    listaReservas.clear();
                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM HH:mm", Locale.getDefault());
                    sdf.setTimeZone(TimeZone.getTimeZone("Europe/Madrid"));
                    for (var doc : snapshots.getDocuments()) {
                        String hora = "";
                        Timestamp ts = doc.getTimestamp("creadoEn");
                        if (ts != null) hora = sdf.format(ts.toDate());
                        listaReservas.add(new Reserva(doc.getId(), doc.getString("nombre"), doc.getString("email"),
                                doc.getString("telefono"), doc.getString("servicio"), doc.getString("fecha"),
                                doc.getString("disponibilidad"), doc.getString("estado"), doc.getString("mensaje"), hora));
                    }
                    adapter.actualizarDatos();
                    if (modoCalendario) calendarView.notifyCalendarChanged();
                });
    }

    @Override public void onCambiarEstado(Reserva r, String nuevoEstado) {
        db.collection("reservas").document(r.getId()).update("estado", nuevoEstado)
                .addOnSuccessListener(v -> {
                    Toast.makeText(getContext(), "Estado: " + nuevoEstado, Toast.LENGTH_SHORT).show();
                    if ("confirmada".equals(nuevoEstado)) {
                        String id = (!r.getEmail().isEmpty() ? r.getEmail() : r.getTelefono())
                                .replaceAll("[^a-zA-Z0-9]", "_");
                        Map<String, Object> cliente = new HashMap<>();
                        cliente.put("nombre", r.getNombre());
                        cliente.put("email", r.getEmail());
                        cliente.put("telefono", r.getTelefono());
                        cliente.put("nivel", 1L);
                        cliente.put("totalSesiones", 1L);
                        db.collection("clientes").document(id).set(cliente, SetOptions.merge());
                    }
                });
    }

    @Override public void onLlamar(Reserva r) {
        String tel = r.getTelefono().replaceAll("[^0-9+]", "");
        if (tel.isEmpty()) { Toast.makeText(getContext(), "Sin telefono", Toast.LENGTH_SHORT).show(); return; }
        startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + tel)));
    }

    @Override public void onWhatsApp(Reserva r) {
        String tel = r.getTelefono().replaceAll("[^0-9]", "");
        if (tel.isEmpty()) { Toast.makeText(getContext(), "Sin telefono", Toast.LENGTH_SHORT).show(); return; }
        if (!tel.startsWith("34")) tel = "34" + tel;
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/" + tel)));
    }

    @Override public void onEliminar(Reserva r) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Eliminar reserva")
                .setMessage("Seguro que quieres eliminar la reserva de " + r.getNombre() + "?")
                .setPositiveButton("Eliminar", (d, w) ->
                        db.collection("reservas").document(r.getId()).delete()
                                .addOnSuccessListener(v -> Toast.makeText(getContext(), "Eliminada", Toast.LENGTH_SHORT).show()))
                .setNegativeButton("Cancelar", null).show();
    }

    @Override public void onDestroyView() {
        super.onDestroyView();
        if (listener != null) listener.remove();
    }
}