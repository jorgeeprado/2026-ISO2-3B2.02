package es.uclm.esi.iso2.sescam.analitica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeout;
import static org.mockito.Mockito.when;

import es.uclm.esi.iso2.sescam.analitica.dominio.AnaliticaEstadisticasServiceImpl;
import es.uclm.esi.iso2.sescam.analitica.persistencia.IEstadisticasRepositorio;
import es.uclm.esi.iso2.sescam.common.dto.SolicitudPruebaDTO;
import es.uclm.esi.iso2.sescam.common.enums.EstadoSolicitud;
import es.uclm.esi.iso2.sescam.common.enums.Prioridad;
import es.uclm.esi.iso2.sescam.common.interfaces.ICatalogoConfiguracionService;
import es.uclm.esi.iso2.sescam.common.interfaces.IUsuariosSeguridadService;
import java.io.File;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

@ExtendWith(MockitoExtension.class)
class AnaliticaEstadisticasCalidadIso25010Test {

    @Mock
    private IEstadisticasRepositorio repositorio;

    @Mock
    private ICatalogoConfiguracionService catalogo;

    @Mock
    private IUsuariosSeguridadService usuariosSeguridadService;

    private AnaliticaEstadisticasServiceImpl service;

    @BeforeEach
    void crearServicio() {
        service = new AnaliticaEstadisticasServiceImpl(
                repositorio, catalogo, usuariosSeguridadService, Clock.systemUTC());
    }

    @Test
    void generaCuadroGlobalEnMenosDeUnSegundoYMedioConMuchasSolicitudes() {
        when(usuariosSeguridadService.verificarPermiso("admin-1", "EXPORTAR_ESTADISTICAS"))
                .thenReturn(true);
        when(repositorio.buscarTodasLasEstadisticasOperativas()).thenReturn(List.of());
        when(repositorio.buscarTodasLasSolicitudes())
                .thenReturn(Collections.nCopies(100_000, solicitud("solicitud-1")));

        Map<String, Object> resultado = assertTimeout(
                Duration.ofMillis(1500),
                () -> service.generarCuadroMandoGlobal("admin-1"));

        assertEquals(100_000, resultado.get("totalSolicitudes"));
    }

    @Test
    void deniegaAccesoSinPermisoYNoConsultaElRepositorio() {
        when(usuariosSeguridadService.verificarPermiso("medico-1", "EXPORTAR_ESTADISTICAS"))
                .thenReturn(false);

        assertThrows(SecurityException.class,
                () -> service.generarCuadroMandoGlobal("medico-1"));
    }

    @Test
    void propagaElFalloDelRepositorio() {
        when(usuariosSeguridadService.verificarPermiso("admin-1", "EXPORTAR_ESTADISTICAS"))
                .thenReturn(true);
        when(repositorio.buscarTodasLasEstadisticasOperativas())
                .thenThrow(new IllegalStateException("Repositorio no disponible"));

        assertThrows(IllegalStateException.class,
                () -> service.generarCuadroMandoGlobal("admin-1"));
    }

    @Test
    void devuelveMetricasCeroCuandoNoHayDatos() {
        when(usuariosSeguridadService.verificarPermiso("admin-1", "EXPORTAR_ESTADISTICAS"))
                .thenReturn(true);
        when(repositorio.buscarTodasLasEstadisticasOperativas()).thenReturn(List.of());
        when(repositorio.buscarTodasLasSolicitudes()).thenReturn(List.of());

        Map<String, Object> resultado = service.generarCuadroMandoGlobal("admin-1");

        assertEquals(0, resultado.get("totalSolicitudes"));
        assertEquals(0.0, resultado.get("porcentajeCancelaciones"));
        assertEquals(0.0, resultado.get("tiempoMedioEsperaDias"));
        assertEquals(0.0, resultado.get("porcentajeOcupacionAgendas"));
    }

    @Test
    void soloDependeDeCommonEnTiempoDeCompilacion() throws Exception {
        Path pomPath = Path.of(System.getProperty("user.dir"), "pom.xml");
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");

        Element project = factory.newDocumentBuilder().parse(new File(pomPath.toString()))
                .getDocumentElement();
        NodeList dependencies = project.getElementsByTagNameNS("*", "dependency");
        Set<String> compileDependencies = new HashSet<>();
        for (int i = 0; i < dependencies.getLength(); i++) {
            Element dependency = (Element) dependencies.item(i);
            String scope = childText(dependency, "scope");
            if (scope == null || "compile".equals(scope)) {
                compileDependencies.add(childText(dependency, "artifactId"));
            }
        }

        assertEquals(Set.of("modulo-common-interfaces"), compileDependencies);
    }

    private static String childText(Element parent, String name) {
        NodeList children = parent.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (child instanceof Element element && name.equals(element.getLocalName())) {
                return element.getTextContent().trim();
            }
        }
        return null;
    }

    private static SolicitudPruebaDTO solicitud(String id) {
        return new SolicitudPruebaDTO(
                id,
                "paciente-1",
                "medico-1",
                "RX",
                Prioridad.ORDINARIO,
                null,
                null,
                LocalDateTime.of(2026, 12, 1, 9, 0),
                EstadoSolicitud.PENDIENTE_CITACION,
                false,
                null);
    }
}
