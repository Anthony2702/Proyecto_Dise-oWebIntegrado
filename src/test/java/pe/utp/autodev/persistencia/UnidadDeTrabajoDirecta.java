package pe.utp.autodev.persistencia;

import java.util.function.Supplier;

/** Doble de prueba: ejecuta el trabajo sin base de datos ni transaccion. */
public class UnidadDeTrabajoDirecta implements UnidadDeTrabajo {

    @Override
    public <R> R ejecutar(Supplier<R> trabajo) {
        return trabajo.get();
    }

    @Override
    public <R> R consultar(Supplier<R> consulta) {
        return consulta.get();
    }
}
