package pe.utp.autodev.fachada;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.LocalDate;
import pe.utp.autodev.config.ConfiguracionApp;
import pe.utp.autodev.dao.ClienteDAO;
import pe.utp.autodev.dao.LicenciaDAO;
import pe.utp.autodev.dao.PagoDAO;
import pe.utp.autodev.dto.IndicadoresDTO;
import pe.utp.autodev.entidad.EstadoLicencia;

/** Fachada del panel de control: calcula los 4 indicadores de la pantalla inicial (RF04). */
@ApplicationScoped
public class PanelFacade {

    @Inject
    private ClienteDAO clienteDAO;

    @Inject
    private LicenciaDAO licenciaDAO;

    @Inject
    private PagoDAO pagoDAO;

    private final int diasCriticos =
            ConfiguracionApp.getInstancia().obtenerEntero("autodev.vencimiento.dias-criticos", 30);

    /** @return clientes activos, licencias vigentes, por vencer y lo recaudado en el anio */
    public IndicadoresDTO obtenerIndicadores() {
        LocalDate hoy = LocalDate.now();
        LocalDate inicioAnio = hoy.withDayOfYear(1);
        LocalDate finAnio = hoy.withDayOfYear(hoy.lengthOfYear());
        return new IndicadoresDTO(
                clienteDAO.contarActivos(),
                licenciaDAO.contarPorEstado(EstadoLicencia.VIGENTE),
                licenciaDAO.contarVigentesQueVencenEntre(hoy, hoy.plusDays(diasCriticos)),
                pagoDAO.sumarEntre(inicioAnio, finAnio));
    }
}
