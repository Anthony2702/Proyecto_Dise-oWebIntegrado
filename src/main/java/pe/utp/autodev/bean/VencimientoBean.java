package pe.utp.autodev.bean;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;
import pe.utp.autodev.dto.LicenciaDTO;
import pe.utp.autodev.dto.NivelAlerta;
import pe.utp.autodev.excepcion.NegocioException;
import pe.utp.autodev.fachada.LicenciaFacade;

/**
 * Managed Bean de vencimientos.xhtml (RF12 y RF13).
 * Los dias llegan por la URL (GET: vencimientos.xhtml?dias=60) o desde el formulario con Ajax.
 */
@Named
@ViewScoped
public class VencimientoBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private LicenciaFacade licenciaFacade;

    private Integer dias = 30;
    private List<LicenciaDTO> lista = List.of();

    /** Consulta las licencias que vencen dentro de los dias indicados. */
    public void consultar() {
        if (dias == null) {
            dias = 30;
        }
        try {
            lista = licenciaFacade.listarVencimientos(dias);
        } catch (NegocioException ex) {
            Mensajes.error(ex.getMessage());
        }
    }

    /** Boton "Excel": descarga los vencimientos del plazo consultado (RF17). */
    public void exportar() {
        if (dias == null) {
            dias = 30;
        }
        try {
            Descarga.excel(licenciaFacade.exportarVencimientos(dias),
                    "vencimientos_" + dias + "_dias_" + LocalDate.now() + ".xlsx");
        } catch (NegocioException ex) {
            Mensajes.error(ex.getMessage());
        }
    }

    /** @return cuantas licencias ya vencieron */
    public long getVencidas() {
        return lista.stream().filter(l -> l.getNivelAlerta() == NivelAlerta.VENCIDA).count();
    }

    /** @return cuantas licencias son criticas (vencen pronto) */
    public long getCriticas() {
        return lista.stream().filter(l -> l.getNivelAlerta() == NivelAlerta.CRITICA).count();
    }

    public int getDiasCriticos() { return licenciaFacade.getDiasCriticos(); }

    public Integer getDias() { return dias; }
    public void setDias(Integer dias) { this.dias = dias; }

    public List<LicenciaDTO> getLista() { return lista; }
}
