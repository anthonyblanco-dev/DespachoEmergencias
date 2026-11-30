package com.cenfotec.despacho.servicio;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Inventa datos verosímiles para probar el sistema rápido: tipos, descripciones, prioridades
 * (un ruido nunca sale como crítico) e intersecciones. Recibe el {@link Random} para poder
 * fijar la semilla en las pruebas.
 */
public final class GeneradorAleatorio {

    public static final List<String> TIPOS_INCIDENTE = List.of("ACCIDENTE", "INCENDIO", "MEDICA", "ROBO", "RUIDO");
    public static final List<String> TIPOS_UNIDAD = List.of("AMBULANCIA", "BOMBEROS", "POLICIA");

    private static final Map<String, List<String>> DESCRIPCIONES = Map.of(
            "ACCIDENTE", List.of("Choque entre dos vehículos", "Motociclista herido", "Atropello de peatón", "Vuelco de vehículo"),
            "INCENDIO", List.of("Incendio en vivienda", "Humo en edificio", "Incendio de lote baldío", "Fuego en local comercial"),
            "MEDICA", List.of("Dolor de pecho", "Persona inconsciente", "Dificultad para respirar", "Caída de adulto mayor"),
            "ROBO", List.of("Asalto a peatón", "Robo en comercio", "Vehículo sustraído", "Intento de robo en vivienda"),
            "RUIDO", List.of("Música a alto volumen", "Fiesta en vía pública", "Ruido de construcción nocturna"));

    /** Prioridad mínima y máxima según el tipo (1 crítica, 5 baja). */
    private static final Map<String, int[]> RANGO_PRIORIDAD = Map.of(
            "ACCIDENTE", new int[]{1, 3}, "INCENDIO", new int[]{1, 3}, "MEDICA", new int[]{1, 3},
            "ROBO", new int[]{2, 4}, "RUIDO", new int[]{4, 5});

    private final Random azar;

    public GeneradorAleatorio(Random azar) {
        this.azar = azar;
    }

    public String tipoIncidente() {
        return TIPOS_INCIDENTE.get(azar.nextInt(TIPOS_INCIDENTE.size()));
    }

    public String descripcion(String tipo) {
        List<String> opciones = DESCRIPCIONES.getOrDefault(tipo, List.of("Emergencia reportada"));
        return opciones.get(azar.nextInt(opciones.size()));
    }

    public int prioridad(String tipo) {
        int[] r = RANGO_PRIORIDAD.getOrDefault(tipo, new int[]{1, 5});
        return r[0] + azar.nextInt(r[1] - r[0] + 1);
    }

    public String tipoUnidad() {
        return TIPOS_UNIDAD.get(azar.nextInt(TIPOS_UNIDAD.size()));
    }

    public int interseccion(Collection<Integer> ids) {
        return ids.stream().skip(azar.nextInt(ids.size())).findFirst().orElseThrow();
    }
}
