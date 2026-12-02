package pe.utp.autodev.dto;

/** Nivel de alerta de una licencia segun su fecha de fin (RF13). */
public enum NivelAlerta {
    /** Ya paso la fecha de fin. */
    VENCIDA,
    /** Vence dentro del plazo critico configurado. */
    CRITICA,
    /** Le queda mas tiempo que el plazo critico. */
    NORMAL,
    /** Fue anulada. */
    ANULADA
}
