package com.cenfotec.despacho.componentes;

import com.cenfotec.despacho.mensajeria.BusMensajes;
import com.cenfotec.despacho.mensajeria.Mensaje.DespachoFallido;
import com.cenfotec.despacho.mensajeria.Mensaje.IncidenteCreado;
import com.cenfotec.despacho.mensajeria.Mensaje.UnidadActualizada;
import com.cenfotec.despacho.mensajeria.Mensaje.UnidadCreada;
import com.cenfotec.despacho.modelo.Incidente;
import com.cenfotec.despacho.servicio.ServicioDespacho;
import com.cenfotec.despacho.servicio.ServicioDespacho.ResultadoDespacho;

import java.util.HashSet;
import java.util.Set;

/**
 * Reparte las unidades sin intervención del operador cuando está activo.
 *
 * <p>Se pone en marcha con tres mensajes: un incidente nuevo, una unidad que queda libre o una unidad recién agregada. En ambos casos
 * recorre los incidentes que siguen esperando <b>del más urgente al menos urgente</b> y asigna a cada uno la
 * unidad libre más cercana de su tipo. Así una unidad escasa nunca se la lleva un incidente leve mientras
 * uno grave espera, y los incidentes que no encontraron unidad se atienden solos cuando alguna se libera.
 * Cada incidente sin unidad se avisa una sola vez con un {@link DespachoFallido}.</p>
 */
public class ComponenteDespachoAutomatico implements Componente {

    private final ServicioDespacho servicio;
    private final Set<Integer> yaAvisados = new HashSet<>();     // solo lo toca el hilo de este componente
    private volatile boolean activo = false;
    private volatile int despachados = 0;
    private volatile int fallidos = 0;
    private BusMensajes bus;

    public ComponenteDespachoAutomatico(ServicioDespacho servicio) {
        this.servicio = servicio;
    }

    @Override
    public String nombre() { return "Despacho automático"; }

    @Override
    public void iniciar(BusMensajes bus) {
        this.bus = bus;
        bus.suscribir(nombre(), m -> {
            if (m instanceof IncidenteCreado || m instanceof UnidadCreada) {
                repartir();
            } else if (m instanceof UnidadActualizada u && "DISPONIBLE".equals(u.unidad().getEstado())) {
                repartir();
            }
        }, IncidenteCreado.class, UnidadActualizada.class, UnidadCreada.class);
    }

    @Override
    public String estado() {
        return (activo ? "Activo" : "Apagado") + " | despachados: " + despachados + " | sin unidad: " + fallidos;
    }

    public boolean isActivo() { return activo; }

    public void setActivo(boolean activo) { this.activo = activo; }

    private void repartir() {
        if (!activo) return;
        for (Incidente incidente : servicio.listarActivos()) {            // ya vienen del más urgente al menos urgente
            if (!"ACTIVO".equals(incidente.getEstado())) continue;
            ResultadoDespacho r = servicio.despachar(incidente.getId());
            if (r.exito()) {
                despachados++;
                yaAvisados.remove(incidente.getId());
            } else if (yaAvisados.add(incidente.getId())) {
                fallidos++;
                bus.publicar(new DespachoFallido(incidente.getId(), r.mensaje()));
            }
        }
    }
}
