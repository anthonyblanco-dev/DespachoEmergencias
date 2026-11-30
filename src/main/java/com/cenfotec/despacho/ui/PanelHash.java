package com.cenfotec.despacho.ui;

import com.cenfotec.despacho.servicio.ServicioDespacho;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.util.List;

/** Muestra cómo está repartido el índice de incidentes (id -> incidente) en la tabla hash dinámica. */
public class PanelHash extends JPanel implements Refrescable {

    private final ServicioDespacho servicio;
    private final JLabel info = new JLabel(" ");
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"Cubeta", "Elementos", "Cadena de claves (id de incidente)"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) { return false; }

        @Override
        public Class<?> getColumnClass(int columna) { return columna == 2 ? String.class : Integer.class; }
    };

    public PanelHash(ServicioDespacho servicio) {
        this.servicio = servicio;
        setLayout(new BorderLayout());
        setBorder(Tema.margen());

        JTable tabla = new JTable(modelo);
        Tema.tabla(tabla);
        tabla.setRowHeight(26);
        tabla.getColumnModel().getColumn(0).setMaxWidth(100);
        tabla.getColumnModel().getColumn(1).setMinWidth(110);
        tabla.getColumnModel().getColumn(1).setMaxWidth(130);
        tabla.getColumnModel().getColumn(1).setCellRenderer(new RenderizadorCarga());

        add(Tema.cabecera("Tabla hash dinámica (índice de incidentes por id)", info), BorderLayout.NORTH);
        add(Tema.scroll(tabla), BorderLayout.CENTER);
        add(Tema.nota("Encadenamiento separado. Cuando el factor de carga supera 0.75 la tabla duplica su capacidad "
                + "y reubica todas las claves (rehash). Verde = una clave en la cubeta; naranja = colisión."), BorderLayout.SOUTH);
    }

    @Override
    public void refrescar() {
        modelo.setRowCount(0);
        List<List<Integer>> cubetas = servicio.distribucionIndice();
        for (int i = 0; i < cubetas.size(); i++) {
            List<Integer> cadena = cubetas.get(i);
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < cadena.size(); j++) {
                if (j > 0) sb.append("  →  ");
                sb.append(cadena.get(j));
            }
            modelo.addRow(new Object[]{i, cadena.size(), sb.toString()});
        }
        info.setText(String.format("Capacidad: %d  ·  Elementos: %d  ·  Factor de carga: %.2f  ·  Redimensionamientos: %d",
                servicio.capacidadIndice(), servicio.elementosIndice(),
                servicio.factorCargaIndice(), servicio.redimensionamientosIndice()));
    }

    /** Pinta de más intenso las cubetas con colisiones. */
    private static class RenderizadorCarga extends Tema.RenderizadorCelda {
        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                                                       boolean foco, int fila, int columna) {
            super.getTableCellRendererComponent(tabla, valor, seleccionada, foco, fila, columna);
            if (!seleccionada) {
                int n = valor instanceof Integer ? (Integer) valor : 0;
                if (n == 1) setBackground(new Color(0xDCFCE7));
                if (n > 1) setBackground(new Color(0xFFE2BD));
            }
            return this;
        }
    }
}
