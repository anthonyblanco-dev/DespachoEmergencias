package com.cenfotec.despacho.ui;

import com.cenfotec.despacho.Arranque;
import com.cenfotec.despacho.componentes.Componente;
import com.cenfotec.despacho.mensajeria.BusMensajes;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.FlowLayout;
import java.util.List;

/** Muestra el bus de mensajes: colas de cada componente, estado de cada uno y el registro de eventos. */
public class PanelMensajeria extends JPanel implements Refrescable {

    private static final String[][] LLAMADAS_DE_PRUEBA = {
            {"8801-0001", "Frente al mercado central"},
            {"8801-0002", "Barrio Escalante, casa azul"},
            {"8801-0003", "Autopista, kilómetro 12"},
            {"8801-0004", "Parque de la Paz"},
            {"8801-0005", "Escuela del centro"}
    };

    private final Arranque.Resultado sistema;
    private final JCheckBox automatico = new JCheckBox("Despacho automático de incidentes nuevos");
    private final JLabel resumen = new JLabel(" ");
    private final JLabel estadoComponentes = new JLabel(" ");
    private final DefaultTableModel modeloColas = new DefaultTableModel(
            new String[]{"Componente (hilo propio)", "Recibidos", "Procesados", "En cola", "Errores"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) { return false; }

        @Override
        public Class<?> getColumnClass(int columna) { return columna == 0 ? String.class : Integer.class; }
    };
    private final DefaultListModel<String> modeloEventos = new DefaultListModel<>();
    private int siguienteLlamadaDePrueba = 0;

    public PanelMensajeria(Arranque.Resultado sistema) {
        this.sistema = sistema;
        setLayout(new BorderLayout(0, 10));
        setBorder(Tema.margen());

        automatico.setOpaque(false);
        automatico.setFocusPainted(false);
        automatico.setSelected(sistema.despachoAutomatico().isActivo());
        automatico.addActionListener(e -> sistema.despachoAutomatico().setActivo(automatico.isSelected()));

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        controles.setOpaque(false);
        controles.add(automatico);
        controles.add(Tema.boton("Simular 5 llamadas", Tema.Tipo.PRIMARIO, this::simularLlamadas));

        estadoComponentes.setFont(Tema.fuente(Font.PLAIN, 12));
        estadoComponentes.setForeground(Tema.TEXTO_SUAVE);
        JPanel cabecera = Tema.cabecera("Mensajería asíncrona (bus de colas)", resumen);
        JPanel norte = new JPanel(new BorderLayout(0, 8));
        norte.setOpaque(false);
        norte.add(cabecera, BorderLayout.NORTH);
        norte.add(controles, BorderLayout.CENTER);
        estadoComponentes.setBorder(BorderFactory.createEmptyBorder(6, 2, 0, 0));
        norte.add(estadoComponentes, BorderLayout.SOUTH);
        add(norte, BorderLayout.NORTH);

        JTable tablaColas = new JTable(modeloColas);
        Tema.tabla(tablaColas);
        JScrollPane scrollColas = Tema.scroll(tablaColas);

        JList<String> listaEventos = new JList<>(modeloEventos);
        listaEventos.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        listaEventos.setFixedCellHeight(22);
        listaEventos.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        JScrollPane scrollEventos = Tema.scroll(listaEventos);

        scrollColas.setPreferredSize(new java.awt.Dimension(100, 34 + 30 * 3 + 4));
        JPanel centro = new JPanel(new BorderLayout(0, 14));
        centro.setOpaque(false);
        centro.add(Tema.seccion("Colas del bus (cada componente consume la suya)", scrollColas), BorderLayout.NORTH);
        centro.add(Tema.seccion("Registro de eventos (el más reciente arriba)", scrollEventos), BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        add(Tema.nota("Quien publica nunca espera: el mensaje queda en la cola de cada componente interesado, "
                + "que lo procesa en su propio hilo y en orden."), BorderLayout.SOUTH);

        // Las colas cambian en segundo plano: se vuelven a leer cada segundo mientras la pestaña se ve
        Timer reloj = new Timer(1000, e -> {
            if (isShowing()) refrescar();
        });
        reloj.start();
    }

    private void simularLlamadas() {
        for (int i = 0; i < 5; i++) {
            String[] datos = LLAMADAS_DE_PRUEBA[siguienteLlamadaDePrueba % LLAMADAS_DE_PRUEBA.length];
            siguienteLlamadaDePrueba++;
            sistema.servicio().recibirLlamada(datos[0], datos[1]);
        }
        refrescar();
    }

    @Override
    public void refrescar() {
        modeloColas.setRowCount(0);
        for (BusMensajes.Estadistica e : sistema.bus().estadisticas()) {
            modeloColas.addRow(new Object[]{e.nombre(), e.recibidos(), e.procesados(), e.pendientes(), e.errores()});
        }
        resumen.setText("Mensajes publicados: " + sistema.bus().totalPublicados()
                + "  ·  Llamadas esperando operador: " + sistema.servicio().llamadasPendientes()
                + "  ·  Datos de: " + sistema.origen());

        StringBuilder sb = new StringBuilder("<html>");
        List<Componente> componentes = sistema.componentes();
        for (Componente c : componentes) {
            sb.append("<b>").append(c.nombre()).append(":</b> ").append(c.estado()).append("&nbsp;&nbsp;&nbsp;&nbsp;");
        }
        if (!sistema.hayNube()) sb.append("<br><b>Sin nube:</b> los cambios solo viven en memoria.");
        estadoComponentes.setText(sb.append("</html>").toString());

        List<String> eventos = sistema.registro().recientes();
        modeloEventos.clear();
        for (String linea : eventos) modeloEventos.addElement(linea);
        automatico.setSelected(sistema.despachoAutomatico().isActivo());
    }
}
