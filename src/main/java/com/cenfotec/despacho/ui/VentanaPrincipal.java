package com.cenfotec.despacho.ui;

import com.cenfotec.despacho.Arranque;

import javax.swing.JFrame;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/** Ventana de la aplicación. El contenido está en {@link PanelPrincipal}. */
public class VentanaPrincipal extends JFrame {

    private final Arranque.Resultado sistema;

    public VentanaPrincipal(Arranque.Resultado sistema) {
        super("Despacho de emergencias");
        this.sistema = sistema;
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setContentPane(new PanelPrincipal(sistema));
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cerrarOrdenadamente();
            }
        });
        setMinimumSize(new Dimension(1000, 640));
        setSize(1240, 800);
        setLocationRelativeTo(null);
    }

    /** Antes de cerrar espera a que se guarden los cambios pendientes en la nube. */
    private void cerrarOrdenadamente() {
        setTitle("Guardando cambios pendientes...");
        sistema.cerrar();
        dispose();
        System.exit(0);
    }
}
