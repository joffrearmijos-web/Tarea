import java.util.*;

public final class Mediciones {
    /** Almacenamiento estático común: un tiempo por método y estructura durante esta sesión. */
    public static final Map<Estado.Tipo,EnumMap<Flujo.Metodo,Long>> TIEMPOS=new EnumMap<>(Estado.Tipo.class);
    static { for(Estado.Tipo t:Estado.Tipo.values())TIEMPOS.put(t,new EnumMap<>(Flujo.Metodo.class)); }
    public interface Trabajo { Object ejecutar(); }
    public static final class Medicion {
        public final Object resultado;
        public final Long nanosegundos;
        public Medicion(Object resultado,Long nanosegundos) { this.resultado=resultado;this.nanosegundos=nanosegundos; }
    }
    public static Medicion medir(Trabajo trabajo) {
        // Se toma el primer instante antes de ejecutar el trabajo.
        long inicio=System.nanoTime();

        // El trabajo se ejecuta una sola vez y conserva su resultado.
        Object resultado=trabajo.ejecutar();

        // Se toma el segundo instante inmediatamente después de completar el trabajo.
        long fin=System.nanoTime();
        return new Medicion(resultado,fin-inicio);
    }
    public static void registrar(Estado.Tipo tipo,Flujo.Metodo metodo,long nanosegundos) {
        // Un tiempo negativo no representa una medición válida.
        if(nanosegundos<0)throw new IllegalArgumentException("Los nanosegundos no pueden ser negativos.");

        // Cada estructura conserva su propio mapa de tiempos por método.
        Map<Flujo.Metodo,Long> tiempos=TIEMPOS.get(tipo);

        // putIfAbsent guarda únicamente el primer tiempo y conserva los registros anteriores.
        tiempos.putIfAbsent(metodo,nanosegundos);
    }
    public static void reiniciar() { for(Map<Flujo.Metodo,Long> tiempos:TIEMPOS.values())tiempos.clear(); }
}
