package pe.utp.autodev.bean;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.time.Year;
import pe.utp.autodev.dto.IndicadoresDTO;
import pe.utp.autodev.fachada.LicenciaFacade;
import pe.utp.autodev.fachada.PanelFacade;

/**
 * Managed Bean de panel.xhtml: muestra los 4 indicadores del panel de control (RF04).
 * Es @RequestScoped: se crea de nuevo cada vez que se abre la pagina, asi los numeros siempre estan al dia.
 */
@Named
@RequestScoped
public class PanelBean {

    @Inject
    private PanelFacade panelFacade;

    @Inject
    private LicenciaFacade licenciaFacade;

    private IndicadoresDTO indicadores;

    /** Pide los indicadores a la fachada al abrir la pagina. */
    @PostConstruct
    public void cargar() {
        indicadores = panelFacade.obtenerIndicadores();
    }

    public IndicadoresDTO getIndicadores() { return indicadores; }

    public int getDiasCriticos() { return licenciaFacade.getDiasCriticos(); }

    public int getAnio() { return Year.now().getValue(); }
}
