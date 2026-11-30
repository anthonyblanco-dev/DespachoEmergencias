package com.cenfotec.despacho.ui;

import com.cenfotec.despacho.Arranque;
import com.cenfotec.despacho.modelo.Unidad;
import com.cenfotec.despacho.servicio.ServicioDespacho.ResultadoDespacho;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/** Contenido de la ventana: cabecera con indicadores, una pestaña por estructura y barra de estado. */
public class PanelPrincipal extends JPanel {

    private final List<Refrescable> paneles = new ArrayList<>();
    private final JTabbedPane pestanas = new JTabbedPane();
    private final PanelMapa panelMapa;
    private final Arranque.Resultado sistema;
    private final AtomicBoolean refrescoPendiente = new AtomicBoolean(false);

    private final Indicador indActivos = new Indicador("Incidentes activos");
    private final Indicador indUnidades = new Indicador("Unidades libres");
    private final Indicador indLlamadas = new Indicador("Llamadas en cola");
    private final Indicador indNube = new Indicador("Base de datos");

    public PanelPrincipal(Arranque.Resultado sistema) {
        super(new BorderLayout());
        this.sistema = sistema;

        PanelIncidentes incidentes = new PanelIncidentes(sistema.servicio(), this::refrescarTodo, this::alDespachar);
        PanelArbolRN arbol = new PanelArbolRN(sistema.servicio());
        panelMapa = new PanelMapa(sistema.servicio());
        PanelHash hash = new PanelHash(sistema.servicio());
        PanelHistorial historial = new PanelHistorial(sistema.servicio());
        PanelMensajeria mensajeria = new PanelMensajeria(sistema);

        Tema.pestanas(pestanas);
        agregar("Incidentes y unidades", incidentes, incidentes);
        agregar("Árbol Rojo-Negro", arbol, arbol);
        agregar("Mapa (grafo)", panelMapa, panelMapa);
        agregar("Tabla hash", hash, hash);
        agregar("Historial (árbol B+)", historial, historial);
        agregar("Mensajería (colas)", mensajeria, mensajeria);
        pestanas.addChangeListener(e -> refrescarTodo());

        add(crearCabecera(), BorderLayout.NORTH);
        add(pestanas, BorderLayout.CENTER);
        add(crearBarraEstado(), BorderLayout.SOUTH);

        // Cuando un componente cambia algo en segundo plano (despacho automático, etc.) se redibuja todo.
        sistema.registro().setAlRecibir(this::pedirRefresco);
        refrescarTodo();
    }

    /** Selecciona una pestaña por su posición (útil para capturas y pruebas). */
    public void mostrarPestana(int indice) {
        pestanas.setSelectedIndex(indice);
    }

    public int cantidadPestanas() {
        return pestanas.getTabCount();
    }

    private void agregar(String titulo, Component componente, Refrescable panel) {
        pestanas.addTab(titulo, componente);
        paneles.add(panel);
    }

    private JPanel crearCabecera() {
        JPanel cabecera = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(Tema.PRIMARIO);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        cabecera.setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 22));

        JLabel titulo = new JLabel("Despacho de emergencias");
        titulo.setFont(Tema.fuente(Font.BOLD, 22));
        titulo.setForeground(Color.WHITE);
        JLabel subtitulo = new JLabel("Estructuras de Datos II  ·  Rojo-Negro, B+, tabla hash, grafo y colas asíncronas");
        subtitulo.setFont(Tema.fuente(Font.PLAIN, 12));
        subtitulo.setForeground(new Color(0xBFD0E8));
        JPanel textos = new JPanel(new BorderLayout(0, 3));
        textos.setOpaque(false);
        textos.add(titulo, BorderLayout.CENTER);
        textos.add(subtitulo, BorderLayout.SOUTH);

        JPanel indicadores = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        indicadores.setOpaque(false);
        indicadores.add(indActivos);
        indicadores.add(indUnidades);
        indicadores.add(indLlamadas);
        indicadores.add(indNube);

        cabecera.add(textos, BorderLayout.WEST);
        cabecera.add(indicadores, BorderLayout.EAST);
        return cabecera;
    }

    private JPanel crearBarraEstado() {
        String persistencia = sistema.hayNube()
                ? "Los cambios se guardan en la nube en segundo plano."
                : "Sin conexión a la nube: los cambios de esta sesión solo viven en memoria.";
        JLabel estado = new JLabel("Datos cargados desde " + sistema.origen() + ". " + persistencia);
        estado.setFont(Tema.fuente(Font.PLAIN, 12));
        estado.setForeground(Tema.TEXTO_SUAVE);
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(Tema.SUPERFICIE);
        barra.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.BORDE),
                BorderFactory.createEmptyBorder(6, 22, 6, 22)));
        barra.add(estado, BorderLayout.WEST);
        return barra;
    }

    /** Vuelve a leer el estado del servicio en todos los paneles (siempre en el hilo de la interfaz). */
    public void refrescarTodo() {
        for (Refrescable p : paneles) p.refrescar();
        actualizarIndicadores();
    }

    private void actualizarIndicadores() {
        var servicio = sistema.servicio();
        List<Unidad> unidades = servicio.getUnidades();
        long libres = unidades.stream().filter(u -> "DISPONIBLE".equals(u.getEstado())).count();
        indActivos.valor(String.valueOf(servicio.cantidadActivos()));
        indUnidades.valor(libres + " de " + unidades.size());
        indLlamadas.valor(String.valueOf(servicio.llamadasPendientes()));
        if (!sistema.hayNube()) {
            indNube.valor("Local");
        } else if (sistema.persistencia() != null && sistema.persistencia().fallidos() > 0) {
            indNube.valor("Con errores");
        } else {
            indNube.valor("Conectada");
        }
    }

    /** Pide un refresco desde cualquier hilo; varios avisos seguidos se juntan en uno solo. */
    private void pedirRefresco() {
        if (refrescoPendiente.compareAndSet(false, true)) {
            SwingUtilities.invokeLater(() -> {
                refrescoPendiente.set(false);
                refrescarTodo();
            });
        }
    }

    /** Tras un despacho, muestra la ruta de la unidad en el mapa. */
    private void alDespachar(ResultadoDespacho r) {
        panelMapa.mostrarRuta(r.ruta(), "Unidad " + r.unidad().getPlaca() + " hacia el incidente #"
                + r.incidente().getId() + "  |  ruta: " + r.ruta() + "  |  tiempo: " + r.minutos() + " min");
        refrescarTodo();
        pestanas.setSelectedComponent(panelMapa);
    }

    /** Tarjeta con un número grande y una etiqueta, en la cabecera. */
    private static final class Indicador extends JPanel {
        private final JLabel valor = new JLabel("-");

        Indicador(String etiqueta) {
            super(new BorderLayout(0, 2));
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
            valor.setFont(Tema.fuente(Font.BOLD, 20));
            valor.setForeground(Color.WHITE);
            JLabel texto = new JLabel(etiqueta);
            texto.setFont(Tema.fuente(Font.PLAIN, 11));
            texto.setForeground(new Color(0xBFD0E8));
            add(valor, BorderLayout.CENTER);
            add(texto, BorderLayout.SOUTH);
        }

        void valor(String v) {
            valor.setText(v);
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(Math.max(d.width, 128), d.height);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(Tema.PRIMARIO_CLARO);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g.dispose();
        }
    }
}
