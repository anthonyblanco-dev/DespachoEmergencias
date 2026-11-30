package com.cenfotec.despacho.ui;

import com.cenfotec.despacho.modelo.Incidente;
import com.cenfotec.despacho.modelo.Interseccion;
import com.cenfotec.despacho.modelo.Llamada;
import com.cenfotec.despacho.modelo.Unidad;
import com.cenfotec.despacho.servicio.GeneradorAleatorio;
import com.cenfotec.despacho.servicio.ServicioDespacho;
import com.cenfotec.despacho.servicio.ServicioDespacho.ResultadoDespacho;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/** Gestión diaria: incidentes activos, llamadas en cola y estado de las unidades. */
public class PanelIncidentes extends JPanel implements Refrescable {

    private static final String[] TIPOS = {"ACCIDENTE", "INCENDIO", "MEDICA", "ROBO", "RUIDO"};

    private final ServicioDespacho servicio;
    private final Runnable alCambiar;
    private final Consumer<ResultadoDespacho> alDespachar;

    private final DefaultTableModel modeloIncidentes = new DefaultTableModel(
            new String[]{"ID", "Prioridad", "Tipo", "Descripción", "Fecha y hora", "Estado", "Intersección", "Unidad"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) { return false; }
    };
    private final DefaultTableModel modeloUnidades = new DefaultTableModel(
            new String[]{"Placa", "Tipo", "Estado", "Intersección", "Incidente asignado"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) { return false; }
    };
    private final JTable tablaIncidentes = new JTable(modeloIncidentes);
    private JTable tablaUnidades;
    private final JLabel llamadas = Tema.chip(" ");

    public PanelIncidentes(ServicioDespacho servicio, Runnable alCambiar, Consumer<ResultadoDespacho> alDespachar) {
        this.servicio = servicio;
        this.alCambiar = alCambiar;
        this.alDespachar = alDespachar;
        setLayout(new BorderLayout(0, 12));
        setBorder(Tema.margen());

        Tema.tabla(tablaIncidentes);
        tablaIncidentes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaIncidentes.getColumnModel().getColumn(0).setMaxWidth(60);
        tablaIncidentes.getColumnModel().getColumn(1).setMaxWidth(100);
        tablaIncidentes.getColumnModel().getColumn(1).setCellRenderer(Tema.renderizadorPrioridad());
        tablaIncidentes.getColumnModel().getColumn(2).setPreferredWidth(110);
        tablaIncidentes.getColumnModel().getColumn(3).setPreferredWidth(220);
        tablaIncidentes.getColumnModel().getColumn(4).setPreferredWidth(160);
        tablaIncidentes.getColumnModel().getColumn(5).setCellRenderer(Tema.renderizadorEstado());
        tablaIncidentes.getColumnModel().getColumn(6).setMinWidth(110);
        tablaIncidentes.getColumnModel().getColumn(6).setMaxWidth(130);

        add(crearBarra(), BorderLayout.NORTH);
        add(Tema.seccion("Incidentes activos (el más urgente primero)", Tema.scroll(tablaIncidentes)), BorderLayout.CENTER);

        tablaUnidades = new JTable(modeloUnidades);
        Tema.tabla(tablaUnidades);
        tablaUnidades.getColumnModel().getColumn(2).setCellRenderer(Tema.renderizadorEstado());
        JScrollPane scrollUnidades = Tema.scroll(tablaUnidades);
        scrollUnidades.setPreferredSize(new Dimension(100, 34 + 30 * 4 + 4));
        add(Tema.seccion("Unidades", scrollUnidades), BorderLayout.SOUTH);
    }

    private JPanel crearBarra() {
        JPanel incidentes = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        incidentes.setOpaque(false);
        incidentes.add(Tema.boton("Nuevo incidente", Tema.Tipo.PRIMARIO, this::nuevoIncidente));
        incidentes.add(Tema.boton("Incidente aleatorio", Tema.Tipo.SECUNDARIO, this::incidenteAleatorio));
        incidentes.add(Tema.boton("Despachar unidad", Tema.Tipo.PRIMARIO, this::despachar));
        incidentes.add(Tema.boton("Reclasificar", Tema.Tipo.SECUNDARIO, this::reclasificar));
        incidentes.add(Tema.boton("Buscar por ID", Tema.Tipo.SECUNDARIO, this::buscar));
        incidentes.add(Tema.boton("Finalizar incidente", Tema.Tipo.PELIGRO, this::cerrar));

        JPanel llamadasYUnidades = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        llamadasYUnidades.setOpaque(false);
        llamadasYUnidades.add(Tema.boton("Recibir llamada", Tema.Tipo.SECUNDARIO, this::recibirLlamada));
        llamadasYUnidades.add(Tema.boton("Atender siguiente", Tema.Tipo.SECUNDARIO, this::atenderLlamada));
        llamadasYUnidades.add(Tema.boton("Atender aleatorio", Tema.Tipo.SECUNDARIO, this::atenderAleatorio));
        llamadasYUnidades.add(llamadas);
        llamadasYUnidades.add(Box.createHorizontalStrut(14));
        llamadasYUnidades.add(Tema.boton("Nueva unidad", Tema.Tipo.SECUNDARIO, this::nuevaUnidad));
        llamadasYUnidades.add(Tema.boton("Unidad aleatoria", Tema.Tipo.SECUNDARIO, this::unidadAleatoria));

        JPanel barra = new JPanel(new GridLayout(2, 1, 0, 8));
        barra.setOpaque(false);
        barra.add(incidentes);
        barra.add(llamadasYUnidades);
        return barra;
    }

    @Override
    public void refrescar() {
        // Qué unidad atiende cada incidente (para mostrarlo en ambas tablas)
        Map<String, Integer> incidentePorPlaca = new HashMap<>();
        int filaSeleccionada = tablaIncidentes.getSelectedRow();
        Integer idSeleccionado = filaSeleccionada < 0 ? null : (Integer) modeloIncidentes.getValueAt(filaSeleccionada, 0);
        modeloIncidentes.setRowCount(0);
        for (Incidente i : servicio.listarActivos()) {
            String placa = servicio.unidadAsignada(i.getId());
            if (placa != null) incidentePorPlaca.put(placa, i.getId());
            modeloIncidentes.addRow(new Object[]{i.getId(), "P" + i.getPrioridad(), i.getTipo(), i.getDescripcion(),
                    Tema.fecha(i.getFechaHora()), i.getEstado(), i.getIdInterseccion(), placa == null ? "-" : placa});
        }
        modeloUnidades.setRowCount(0);
        for (Unidad u : servicio.getUnidades()) {
            Integer id = incidentePorPlaca.get(u.getPlaca());
            modeloUnidades.addRow(new Object[]{u.getPlaca(), u.getTipo(), u.getEstado(), u.getIdInterseccion(),
                    id == null ? "-" : "#" + id});
        }
        llamadas.setText("Llamadas en cola: " + servicio.llamadasPendientes());
        llamadas.revalidate();
        if (idSeleccionado != null) seleccionar(idSeleccionado);     // mantiene la selección al redibujar
    }

    // ---------- Acciones ----------

    private void nuevoIncidente() {
        JComboBox<String> tipo = new JComboBox<>(TIPOS);
        JTextField descripcion = new JTextField(20);
        JSpinner prioridad = new JSpinner(new SpinnerNumberModel(3, 1, 5, 1));
        JComboBox<Interseccion> interseccion = comboIntersecciones();
        JPanel form = formulario("Tipo:", tipo, "Descripción:", descripcion,
                "Prioridad (1 crítica - 5 baja):", prioridad, "Intersección:", interseccion);
        if (JOptionPane.showConfirmDialog(this, form, "Nuevo incidente",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        if (descripcion.getText().isBlank()) {
            aviso("La descripción no puede estar vacía.");
            return;
        }
        Incidente nuevo = servicio.crearIncidente((String) tipo.getSelectedItem(), descripcion.getText().trim(),
                (Integer) prioridad.getValue(), ((Interseccion) interseccion.getSelectedItem()).getId());
        alCambiar.run();
        seleccionar(nuevo.getId());
    }

    private void incidenteAleatorio() {
        Incidente nuevo = servicio.crearIncidenteAleatorio();
        alCambiar.run();
        seleccionar(nuevo.getId());
    }

    private void atenderAleatorio() {
        Incidente creado = servicio.atenderSiguienteLlamadaAleatoria();
        if (creado == null) {
            aviso("No hay llamadas pendientes.");
            return;
        }
        alCambiar.run();
        seleccionar(creado.getId());
    }

    private void nuevaUnidad() {
        JTextField placa = new JTextField(12);
        JComboBox<String> tipo = new JComboBox<>(GeneradorAleatorio.TIPOS_UNIDAD.toArray(new String[0]));
        JComboBox<Interseccion> interseccion = comboIntersecciones();
        JPanel form = formulario("Placa:", placa, "Tipo de unidad:", tipo, "Intersección donde está:", interseccion);
        if (JOptionPane.showConfirmDialog(this, form, "Nueva unidad",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try {
            Unidad u = servicio.agregarUnidad(placa.getText(), (String) tipo.getSelectedItem(),
                    ((Interseccion) interseccion.getSelectedItem()).getId());
            alCambiar.run();
            seleccionarUnidad(u.getPlaca());
        } catch (IllegalArgumentException e) {
            aviso(e.getMessage());
        }
    }

    private void unidadAleatoria() {
        Unidad u = servicio.agregarUnidadAleatoria();
        alCambiar.run();
        seleccionarUnidad(u.getPlaca());
    }

    private void reclasificar() {
        Integer id = idSeleccionado();
        if (id == null) return;
        JSpinner prioridad = new JSpinner(new SpinnerNumberModel(3, 1, 5, 1));
        JPanel form = formulario("Nueva prioridad para #" + id + " (1-5):", prioridad);
        if (JOptionPane.showConfirmDialog(this, form, "Reclasificar",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        servicio.reclasificar(id, (Integer) prioridad.getValue());
        alCambiar.run();
        seleccionar(id);
    }

    private void despachar() {
        Integer id = idSeleccionado();
        if (id == null) return;
        ResultadoDespacho r = servicio.despachar(id);
        if (!r.exito()) {
            aviso(r.mensaje());
            return;
        }
        JOptionPane.showMessageDialog(this, r.mensaje() + "\nRuta: " + r.ruta() + "\nTiempo estimado: "
                + r.minutos() + " min", "Despacho", JOptionPane.INFORMATION_MESSAGE);
        alDespachar.accept(r);
    }

    private void cerrar() {
        Integer id = idSeleccionado();
        if (id == null) return;
        Incidente incidente = servicio.buscarIncidente(id);
        String destino = incidente != null && incidente.getPlacaAsignada() != null
                ? "\nLa unidad " + incidente.getPlacaAsignada() + " quedará libre en la intersección "
                + incidente.getIdInterseccion() + "." : "";
        if (JOptionPane.showConfirmDialog(this, "¿Finalizar el incidente #" + id + "? Pasará al historial." + destino,
                "Finalizar incidente", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        servicio.cerrarIncidente(id);
        alCambiar.run();
    }

    private void buscar() {
        String texto = JOptionPane.showInputDialog(this, "ID del incidente:", "Buscar", JOptionPane.QUESTION_MESSAGE);
        if (texto == null) return;
        try {
            int id = Integer.parseInt(texto.trim());
            Incidente i = servicio.buscarIncidente(id);
            if (i == null) {
                aviso("No se encontró un incidente activo con ID " + id + ".");
            } else {
                seleccionar(id);
            }
        } catch (NumberFormatException e) {
            aviso("Escribe un número válido.");
        }
    }

    private void recibirLlamada() {
        JTextField telefono = new JTextField(14);
        JTextField ubicacion = new JTextField(20);
        JPanel form = formulario("Teléfono:", telefono, "Ubicación referida:", ubicacion);
        if (JOptionPane.showConfirmDialog(this, form, "Recibir llamada",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        if (telefono.getText().isBlank()) {
            aviso("El teléfono no puede estar vacío.");
            return;
        }
        servicio.recibirLlamada(telefono.getText().trim(), ubicacion.getText().trim());
        alCambiar.run();
    }

    private void atenderLlamada() {
        Llamada siguiente = servicio.verSiguienteLlamada();
        if (siguiente == null) {
            aviso("No hay llamadas pendientes.");
            return;
        }
        JComboBox<String> tipo = new JComboBox<>(TIPOS);
        JSpinner prioridad = new JSpinner(new SpinnerNumberModel(3, 1, 5, 1));
        JComboBox<Interseccion> interseccion = comboIntersecciones();
        JPanel form = formulario("Llamada:", new JLabel(siguiente.getTelefono() + " - " + siguiente.getUbicacionReferida()),
                "Tipo de emergencia:", tipo, "Prioridad (1-5):", prioridad, "Intersección:", interseccion);
        if (JOptionPane.showConfirmDialog(this, form, "Atender llamada",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        Incidente creado = servicio.atenderSiguienteLlamada((String) tipo.getSelectedItem(),
                (Integer) prioridad.getValue(), ((Interseccion) interseccion.getSelectedItem()).getId());
        alCambiar.run();
        if (creado != null) seleccionar(creado.getId());
    }

    // ---------- Auxiliares ----------

    private JComboBox<Interseccion> comboIntersecciones() {
        return new JComboBox<>(servicio.getIntersecciones().values().toArray(new Interseccion[0]));
    }

    private JPanel formulario(Object... filas) {
        JPanel p = new JPanel(new GridLayout(0, 2, 10, 10));      // pares etiqueta, componente
        p.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        for (int i = 0; i < filas.length; i += 2) {
            p.add(new JLabel((String) filas[i]));
            p.add((java.awt.Component) filas[i + 1]);
        }
        return p;
    }

    private Integer idSeleccionado() {
        int fila = tablaIncidentes.getSelectedRow();
        if (fila < 0) {
            aviso("Selecciona un incidente de la tabla.");
            return null;
        }
        return (Integer) modeloIncidentes.getValueAt(fila, 0);
    }

    private void seleccionar(int id) {
        for (int fila = 0; fila < modeloIncidentes.getRowCount(); fila++) {
            if (((Integer) modeloIncidentes.getValueAt(fila, 0)) == id) {
                tablaIncidentes.setRowSelectionInterval(fila, fila);
                tablaIncidentes.scrollRectToVisible(tablaIncidentes.getCellRect(fila, 0, true));
                return;
            }
        }
    }

    private void seleccionarUnidad(String placa) {
        for (int fila = 0; fila < modeloUnidades.getRowCount(); fila++) {
            if (placa.equals(modeloUnidades.getValueAt(fila, 0))) {
                tablaUnidades.setRowSelectionInterval(fila, fila);
                tablaUnidades.scrollRectToVisible(tablaUnidades.getCellRect(fila, 0, true));
                return;
            }
        }
    }

    private void aviso(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Aviso", JOptionPane.WARNING_MESSAGE);
    }
}
