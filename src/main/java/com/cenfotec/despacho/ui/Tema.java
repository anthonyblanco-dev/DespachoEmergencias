package com.cenfotec.despacho.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicSplitPaneDivider;
import javax.swing.plaf.basic.BasicSplitPaneUI;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GraphicsEnvironment;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Function;

/**
 * Aspecto común de toda la interfaz: colores, tipografía y componentes ya estilizados
 * (botones planos, tablas con filas alternadas, pestañas, barras de desplazamiento).
 * Se usa llamando a {@link #instalar()} una sola vez antes de crear cualquier ventana.
 */
public final class Tema {

    public static final Color FONDO = new Color(0xF3F5F9);
    public static final Color SUPERFICIE = Color.WHITE;
    public static final Color PRIMARIO = new Color(0x1B3556);
    public static final Color PRIMARIO_CLARO = new Color(0x2A4D7C);
    public static final Color ACENTO = new Color(0x2563EB);
    public static final Color PELIGRO = new Color(0xB91C1C);
    public static final Color TEXTO = new Color(0x1F2937);
    public static final Color TEXTO_SUAVE = new Color(0x6B7280);
    public static final Color BORDE = new Color(0xD5DBE5);
    public static final Color ZEBRA = new Color(0xF8FAFD);
    public static final Color SELECCION = new Color(0xDCE8FF);

    private static final String FAMILIA = elegirFamilia();

    private Tema() {
    }

    // ------------------------------------------------------------------ instalación

    /** Activa el aspecto: debe llamarse antes de crear componentes. */
    public static void instalar() {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // se queda con el aspecto por defecto de Swing
        }
        FontUIResource normal = new FontUIResource(fuente(Font.PLAIN, 13));
        for (String clave : new String[]{"Label.font", "Button.font", "ToggleButton.font", "CheckBox.font",
                "ComboBox.font", "TextField.font", "FormattedTextField.font", "Spinner.font", "List.font",
                "Table.font", "TabbedPane.font", "OptionPane.messageFont", "OptionPane.buttonFont",
                "TitledBorder.font", "TextArea.font", "ToolTip.font", "TextPane.font"}) {
            UIManager.put(clave, normal);
        }
        UIManager.put("OptionPane.okButtonText", "Aceptar");
        UIManager.put("OptionPane.cancelButtonText", "Cancelar");
        UIManager.put("OptionPane.yesButtonText", "Sí");
        UIManager.put("OptionPane.noButtonText", "No");
        UIManager.put("OptionPane.titleText", "Mensaje");
        UIManager.put("Panel.background", new ColorUIResource(FONDO));
        UIManager.put("OptionPane.background", new ColorUIResource(FONDO));
        UIManager.put("OptionPane.messageForeground", new ColorUIResource(TEXTO));
        UIManager.put("Label.foreground", new ColorUIResource(TEXTO));
        UIManager.put("CheckBox.background", new ColorUIResource(FONDO));
        UIManager.put("CheckBox.foreground", new ColorUIResource(TEXTO));
        UIManager.put("List.background", new ColorUIResource(SUPERFICIE));
        UIManager.put("List.selectionBackground", new ColorUIResource(SELECCION));
        UIManager.put("List.selectionForeground", new ColorUIResource(TEXTO));
        UIManager.put("ComboBox.background", new ColorUIResource(SUPERFICIE));
        UIManager.put("ComboBox.selectionBackground", new ColorUIResource(SELECCION));
        UIManager.put("ComboBox.selectionForeground", new ColorUIResource(TEXTO));
        UIManager.put("TextField.background", new ColorUIResource(SUPERFICIE));
        UIManager.put("TextField.border", new javax.swing.plaf.BorderUIResource(campoBorde()));
        UIManager.put("TextField.selectionBackground", new ColorUIResource(SELECCION));
        UIManager.put("TextField.selectionForeground", new ColorUIResource(TEXTO));
        UIManager.put("Spinner.border", new javax.swing.plaf.BorderUIResource(BorderFactory.createLineBorder(BORDE)));
        UIManager.put("ScrollPane.border", new javax.swing.plaf.BorderUIResource(BorderFactory.createLineBorder(BORDE)));
        UIManager.getLookAndFeelDefaults().put("Button.gradient", null);     // botones de los diálogos sin degradado
    }

    private static Border campoBorde() {
        return BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDE),
                BorderFactory.createEmptyBorder(5, 8, 5, 8));
    }

    private static String elegirFamilia() {
        Set<String> disponibles = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String f : new String[]{"Segoe UI", "SF Pro Text", "Helvetica Neue", "Inter", "Noto Sans", "DejaVu Sans", "Arial"}) {
            if (disponibles.contains(f)) return f;
        }
        return Font.SANS_SERIF;
    }

    public static Font fuente(int estilo, float tamano) {
        return new Font(FAMILIA, estilo, 1).deriveFont(estilo, tamano);
    }

    public static Border margen() {
        return BorderFactory.createEmptyBorder(14, 16, 14, 16);
    }

    /** Fecha ISO "2026-11-10T08:20:00" mostrada como "2026-11-10 08:20:00". */
    public static String fecha(String iso) {
        return iso == null ? "" : iso.replace('T', ' ');
    }

    // ------------------------------------------------------------------ componentes sueltos

    public enum Tipo { PRIMARIO, SECUNDARIO, PELIGRO }

    public static JButton boton(String texto, Tipo tipo, Runnable accion) {
        Boton b = new Boton(texto, tipo);
        b.addActionListener(e -> accion.run());
        return b;
    }

    /** Título grande con una línea de detalle debajo (estadísticas de la estructura). */
    public static JPanel cabecera(String titulo, JLabel detalle) {
        JPanel p = new JPanel(new BorderLayout(0, 2));
        p.setOpaque(false);
        JLabel t = new JLabel(titulo);
        t.setFont(fuente(Font.BOLD, 16));
        detalle.setForeground(TEXTO_SUAVE);
        detalle.setFont(fuente(Font.PLAIN, 12));
        p.add(t, BorderLayout.NORTH);
        p.add(detalle, BorderLayout.SOUTH);
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        return p;
    }

    /** Texto pequeño y gris para leyendas al pie. */
    public static JLabel nota(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(fuente(Font.PLAIN, 12));
        l.setForeground(TEXTO_SUAVE);
        l.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        return l;
    }

    /** Subtítulo en negrita encima de un contenido. */
    public static JPanel seccion(String titulo, JComponent contenido) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        JLabel l = new JLabel(titulo);
        l.setFont(fuente(Font.BOLD, 13));
        p.add(l, BorderLayout.NORTH);
        p.add(contenido, BorderLayout.CENTER);
        return p;
    }

    /** Cápsula con un dato corto (por ejemplo "Llamadas en cola: 3"). */
    public static JLabel chip(String texto) {
        return new Chip(texto);
    }

    public static JScrollPane scroll(Component contenido) {
        JScrollPane s = new JScrollPane(contenido);
        s.setBorder(BorderFactory.createLineBorder(BORDE));
        s.getViewport().setBackground(SUPERFICIE);
        s.getVerticalScrollBar().setUI(new UiBarra());
        s.getHorizontalScrollBar().setUI(new UiBarra());
        s.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        s.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 10));
        s.getVerticalScrollBar().setUnitIncrement(16);
        return s;
    }

    public static void dividir(JSplitPane s) {
        s.setUI(new BasicSplitPaneUI() {
            @Override
            public BasicSplitPaneDivider createDefaultDivider() {
                return new BasicSplitPaneDivider(this) {
                    @Override
                    public void paint(Graphics g) {
                        g.setColor(FONDO);
                        g.fillRect(0, 0, getWidth(), getHeight());
                    }
                };
            }
        });
        s.setBorder(null);
        s.setDividerSize(14);
        s.setOpaque(false);
    }

    public static void pestanas(JTabbedPane p) {
        p.setUI(new UiPestanas());
        p.setOpaque(true);
        p.setBackground(FONDO);
        p.setFont(fuente(Font.BOLD, 13));
        p.setForeground(TEXTO_SUAVE);
    }

    // ------------------------------------------------------------------ tablas

    public static void tabla(JTable t) {
        t.setRowHeight(30);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFillsViewportHeight(true);
        t.setBackground(SUPERFICIE);
        t.setSelectionBackground(SELECCION);
        t.setSelectionForeground(TEXTO);
        t.setFont(fuente(Font.PLAIN, 13));
        RenderizadorCelda celda = new RenderizadorCelda();
        t.setDefaultRenderer(Object.class, celda);
        t.setDefaultRenderer(Number.class, celda);
        JTableHeader h = t.getTableHeader();
        h.setDefaultRenderer(new RenderizadorEncabezado());
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(0, 34));
    }

    /** Pinta una columna "P1".."P5" como cápsula de color. */
    public static DefaultTableCellRenderer renderizadorPrioridad() {
        return new RenderizadorPildora(Tema::coloresPrioridad);
    }

    /** Pinta una columna de estado (ACTIVO, ASIGNADO, DISPONIBLE...) como cápsula de color. */
    public static DefaultTableCellRenderer renderizadorEstado() {
        return new RenderizadorPildora(Tema::coloresEstado);
    }

    private static Color[] coloresPrioridad(String texto) {
        return switch (texto) {
            case "P1" -> new Color[]{new Color(0xFEE2E2), new Color(0xB91C1C)};
            case "P2" -> new Color[]{new Color(0xFFEDD5), new Color(0xC2410C)};
            case "P3" -> new Color[]{new Color(0xFEF9C3), new Color(0xA16207)};
            case "P4" -> new Color[]{new Color(0xDBEAFE), new Color(0x1D4ED8)};
            default -> new Color[]{new Color(0xE5E7EB), new Color(0x4B5563)};
        };
    }

    private static Color[] coloresEstado(String texto) {
        return switch (texto) {
            case "ACTIVO" -> new Color[]{new Color(0xFFEDD5), new Color(0xC2410C)};
            case "ASIGNADO" -> new Color[]{new Color(0xDBEAFE), new Color(0x1D4ED8)};
            case "DISPONIBLE" -> new Color[]{new Color(0xDCFCE7), new Color(0x15803D)};
            case "OCUPADA" -> new Color[]{new Color(0xFEE2E2), new Color(0xB91C1C)};
            default -> new Color[]{new Color(0xE5E7EB), new Color(0x4B5563)};
        };
    }

    /** Celda normal: relleno interno, filas alternadas, números centrados. */
    public static class RenderizadorCelda extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                                                       boolean foco, int fila, int columna) {
            super.getTableCellRendererComponent(tabla, valor, seleccionada, false, fila, columna);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            setHorizontalAlignment(valor instanceof Number ? CENTER : LEFT);
            if (!seleccionada) {
                setBackground(fila % 2 == 0 ? SUPERFICIE : ZEBRA);
                setForeground(TEXTO);
            }
            return this;
        }
    }

    private static class RenderizadorEncabezado extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                                                       boolean foco, int fila, int columna) {
            super.getTableCellRendererComponent(tabla, valor, false, false, fila, columna);
            setOpaque(true);
            setBackground(new Color(0xEDF1F7));
            setForeground(new Color(0x4B5563));
            setFont(fuente(Font.BOLD, 12));
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BORDE),
                    BorderFactory.createEmptyBorder(0, 10, 0, 10)));
            Class<?> tipo = columna < tabla.getColumnCount() ? tabla.getColumnClass(columna) : Object.class;
            setHorizontalAlignment(Number.class.isAssignableFrom(tipo) ? CENTER : LEFT);
            return this;
        }
    }

    private static class RenderizadorPildora extends RenderizadorCelda {
        private final Function<String, Color[]> colores;
        private Color[] actuales = {Color.LIGHT_GRAY, Color.DARK_GRAY};

        RenderizadorPildora(Function<String, Color[]> colores) {
            this.colores = colores;
        }

        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                                                       boolean foco, int fila, int columna) {
            super.getTableCellRendererComponent(tabla, valor, seleccionada, foco, fila, columna);
            actuales = colores.apply(valor == null ? "" : valor.toString());
            return this;
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setColor(getBackground());
            g.fillRect(0, 0, getWidth(), getHeight());
            String texto = getText() == null ? "" : getText();
            g.setFont(fuente(Font.BOLD, 11));
            FontMetrics fm = g.getFontMetrics();
            int ancho = fm.stringWidth(texto) + 18;
            int alto = fm.getHeight() + 4;
            int x = 10;
            int y = (getHeight() - alto) / 2;
            g.setColor(actuales[0]);
            g.fillRoundRect(x, y, ancho, alto, alto, alto);
            g.setColor(actuales[1]);
            g.drawString(texto, x + 9, y + (alto + fm.getAscent() - fm.getDescent()) / 2);
            g.dispose();
        }
    }

    // ------------------------------------------------------------------ clases de apoyo

    private static final class Boton extends JButton {
        private final Tipo tipo;

        Boton(String texto, Tipo tipo) {
            super(texto);
            this.tipo = tipo;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setFont(fuente(Font.BOLD, 12));
            setForeground(tipo == Tipo.SECUNDARIO ? TEXTO : Color.WHITE);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color base = switch (tipo) {
                case PRIMARIO -> ACENTO;
                case PELIGRO -> PELIGRO;
                case SECUNDARIO -> Color.WHITE;
            };
            if (getModel().isPressed()) {
                base = tipo == Tipo.SECUNDARIO ? new Color(0xE2E8F2) : oscurecer(base, 0.8f);
            } else if (getModel().isRollover()) {
                base = tipo == Tipo.SECUNDARIO ? new Color(0xEEF2F8) : oscurecer(base, 0.9f);
            }
            g.setColor(base);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            if (tipo == Tipo.SECUNDARIO) {
                g.setColor(BORDE);
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            }
            g.dispose();
            super.paintComponent(g0);
        }

        private static Color oscurecer(Color c, float factor) {
            return new Color((int) (c.getRed() * factor), (int) (c.getGreen() * factor), (int) (c.getBlue() * factor));
        }
    }

    private static final class Chip extends JLabel {
        Chip(String texto) {
            super(texto);
            setOpaque(false);
            setFont(fuente(Font.BOLD, 12));
            setForeground(PRIMARIO);
            setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(SELECCION);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
            g.dispose();
            super.paintComponent(g0);
        }
    }

    private static final class UiBarra extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(0xB8C2D2);
            trackColor = SUPERFICIE;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return botonVacio();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return botonVacio();
        }

        private JButton botonVacio() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setMinimumSize(new Dimension(0, 0));
            b.setMaximumSize(new Dimension(0, 0));
            return b;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, java.awt.Rectangle r) {
            g.setColor(trackColor);
            g.fillRect(r.x, r.y, r.width, r.height);
        }

        @Override
        protected void paintThumb(Graphics g0, JComponent c, java.awt.Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) return;
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(thumbColor);
            g.fillRoundRect(r.x + 1, r.y + 1, r.width - 2, r.height - 2, 8, 8);
            g.dispose();
        }
    }

    private static final class UiPestanas extends BasicTabbedPaneUI {
        @Override
        protected void installDefaults() {
            super.installDefaults();
            tabInsets = new Insets(11, 20, 11, 20);
            selectedTabPadInsets = new Insets(0, 0, 0, 0);
            tabAreaInsets = new Insets(0, 0, 0, 0);
            contentBorderInsets = new Insets(0, 0, 0, 0);
        }

        @Override
        protected void paintTabBackground(Graphics g, int placement, int indice, int x, int y, int w, int h,
                                          boolean seleccionada) {
            g.setColor(seleccionada ? SUPERFICIE : FONDO);
            g.fillRect(x, y, w, h);
        }

        @Override
        protected void paintTabBorder(Graphics g, int placement, int indice, int x, int y, int w, int h,
                                      boolean seleccionada) {
            if (seleccionada) {
                g.setColor(ACENTO);
                g.fillRect(x, y + h - 3, w, 3);
            }
        }

        @Override
        protected void paintFocusIndicator(Graphics g, int placement, java.awt.Rectangle[] rects, int indice,
                                           java.awt.Rectangle iconRect, java.awt.Rectangle textRect,
                                           boolean seleccionada) {
            // sin recuadro de foco
        }

        @Override
        protected void paintContentBorder(Graphics g, int placement, int seleccionada) {
            int alto = calculateTabAreaHeight(placement, runCount, maxTabHeight);
            g.setColor(BORDE);
            g.drawLine(0, alto - 1, tabPane.getWidth(), alto - 1);
        }
    }
}
