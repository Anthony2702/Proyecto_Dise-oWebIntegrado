package pe.utp.autodev.fachada;

import com.google.common.base.Preconditions;
import java.time.Clock;
import java.time.LocalDate;
import pe.utp.autodev.dao.ClienteDAO;
import pe.utp.autodev.dao.LicenciaDAO;
import pe.utp.autodev.dao.PagoDAO;
import pe.utp.autodev.dto.IndicadoresDTO;
import pe.utp.autodev.entidad.EstadoLicencia;
import pe.utp.autodev.persistencia.UnidadDeTrabajo;

/** Indicadores del panel de control (RF04) (patron Facade). */
public class PanelFacade {

    private final ClienteDAO clientes;
    private final LicenciaDAO licencias;
    private final PagoDAO pagos;
    private final UnidadDeTrabajo uow;
    private final Clock reloj;
    private final int diasCriticos;

    /**
     * @param clientes acceso a clientes
     * @param licencias acceso a licencias
     * @param pagos acceso a pagos
     * @param uow unidad de trabajo
     * @param reloj reloj para la fecha actual
     * @param diasCriticos plazo para contar licencias por vencer
     */
    public PanelFacade(ClienteDAO clientes, LicenciaDAO licencias, PagoDAO pagos,
                       UnidadDeTrabajo uow, Clock reloj, int diasCriticos) {
        this.clientes = Preconditions.checkNotNull(clientes);
        this.licencias = Preconditions.checkNotNull(licencias);
        this.pagos = Preconditions.checkNotNull(pagos);
        this.uow = Preconditions.checkNotNull(uow);
        this.reloj = Preconditions.checkNotNull(reloj);
        this.diasCriticos = diasCriticos;
    }

    /** @return clientes activos, licencias vigentes, por vencer y recaudacion del anio */
    public IndicadoresDTO obtenerIndicadores() {
        LocalDate hoy = LocalDate.now(reloj);
        return uow.consultar(() -> new IndicadoresDTO(
                clientes.contarActivos(),
                licencias.contarPorEstado(EstadoLicencia.VIGENTE),
                licencias.contarVigentesQueVencenEntre(hoy, hoy.plusDays(diasCriticos)),
                pagos.sumarEntre(hoy.withDayOfYear(1), hoy.withDayOfYear(hoy.lengthOfYear()))));
    }
}
