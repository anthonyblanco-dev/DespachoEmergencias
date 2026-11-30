package com.cenfotec.despacho.modelo;

public class Unidad {
    private String placa;
    private String tipo;            // AMBULANCIA, BOMBEROS, POLICIA
    private volatile String estado; // DISPONIBLE, OCUPADA (volatile: lo lee la interfaz desde otro hilo)
    private volatile int idInterseccion;   // dónde está la unidad (cambia al terminar un servicio)

    public Unidad(String placa, String tipo, String estado, int idInterseccion) {
        this.placa = placa;
        this.tipo = tipo;
        this.estado = estado;
        this.idInterseccion = idInterseccion;
    }

    public String getPlaca() { return placa; }
    public String getTipo() { return tipo; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public int getIdInterseccion() { return idInterseccion; }
    public void setIdInterseccion(int idInterseccion) { this.idInterseccion = idInterseccion; }

    /** Copia independiente para los mensajes del bus. */
    public Unidad copia() {
        return new Unidad(placa, tipo, estado, idInterseccion);
    }

    @Override
    public String toString() {
        return placa + " (" + tipo + ", " + estado + ", intersección " + idInterseccion + ")";
    }
}
