package pe.utp.autodev.entidad;

/** Ciclo de vida de una licencia anual. */
public enum EstadoLicencia {
    /** Dentro de su periodo de vigencia. */
    VIGENTE,
    /** La fecha de fin ya paso. */
    VENCIDA,
    /** Cancelada antes de terminar su periodo. */
    ANULADA
}
