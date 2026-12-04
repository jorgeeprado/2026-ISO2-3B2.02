package es.uclm.esi.iso2.sescam.notificaciones.dominio;

import es.uclm.esi.iso2.sescam.common.dto.CitaDTO;
import es.uclm.esi.iso2.sescam.common.dto.IncidenciaDTO;
import es.uclm.esi.iso2.sescam.common.enums.TipoIncidencia;
import es.uclm.esi.iso2.sescam.common.interfaces.ConsultaCitasService;
import es.uclm.esi.iso2.sescam.common.interfaces.IAuditoriaService;
import es.uclm.esi.iso2.sescam.common.interfaces.IUsuariosSeguridadService;
import es.uclm.esi.iso2.sescam.notificaciones.persistencia.IIncidenciaRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * CU-04 / RF-04: comunicar incidencias y encuestas de satisfacción.
 *
 * <p>Los puertos de otros módulos se consumen solo por sus contratos comunes (RNF-09) y con fallo cerrado:
 * si un puerto necesario no está configurado o falla, la operación se rechaza y no se persiste nada (D-042).</p>
 */
@Service
public class GestionIncidenciasService implements IGestionIncidenciasService {

    /** Longitud máxima de la descripción de una incidencia o del comentario de una encuesta. */
    public static final int LONGITUD_MAXIMA_DESCRIPCION = 2000;

    static final int LONGITUD_MAXIMA_IDENTIFICADOR = 255;
    static final int PUNTUACION_MINIMA = 1;
    static final int PUNTUACION_MAXIMA = 5;

    static final String PERMISO_COMUNICAR_INCIDENCIA = "COMUNICAR_INCIDENCIA";
    static final String PERMISO_REALIZAR_ENCUESTA = "REALIZAR_ENCUESTA";
    static final String PERMISO_REGISTRAR_INCIDENCIA = "REGISTRAR_INCIDENCIA";

    static final String ORIGEN_MODULO = "modulo-notificaciones-calidad";
    static final String ACTOR_NO_IDENTIFICADO = "NO_IDENTIFICADO";
    static final String RECURSO_AUDITADO = "INCIDENCIA_CLINICA:";

    private final IIncidenciaRepository repository;
    private final IUsuariosSeguridadService seguridad;
    private final ConsultaCitasService citas;
    private final IAuditoriaService auditoria;
    private final Clock clock;

    @Autowired
    public GestionIncidenciasService(
            IIncidenciaRepository repository,
            ObjectProvider<IUsuariosSeguridadService> seguridad,
            ObjectProvider<ConsultaCitasService> citas,
            ObjectProvider<IAuditoriaService> auditoria,
            Clock clock) {
        this(repository, seguridad.getIfAvailable(), citas.getIfAvailable(), auditoria.getIfAvailable(), clock);
    }

    /**
     * @param seguridad puerto RBAC del Módulo 5; puede ser {@code null} si no está desplegado
     * @param citas puerto de consulta de citas del Módulo 1; puede ser {@code null} si no está desplegado
     * @param auditoria puerto de auditoría del Módulo 5; puede ser {@code null} si no está desplegado
     */
    public GestionIncidenciasService(
            IIncidenciaRepository repository,
            IUsuariosSeguridadService seguridad,
            ConsultaCitasService citas,
            IAuditoriaService auditoria,
            Clock clock) {
        this.repository = Objects.requireNonNull(repository, "El repositorio de incidencias no puede ser nulo");
        this.seguridad = seguridad;
        this.citas = citas;
        this.auditoria = auditoria;
        this.clock = Objects.requireNonNull(clock, "El reloj no puede ser nulo");
    }

    @Override
    public IncidenciaDTO registrar(IncidenciaDTO incidencia) {
        return persistir(validar(incidencia), null, ORIGEN_MODULO);
    }

    @Override
    public IncidenciaDTO registrar(IncidenciaDTO incidencia, String usuarioSolicitanteId, String ipOrigen) {
        String solicitante = identificar(usuarioSolicitanteId);
        IncidenciaDTO validada = validar(incidencia);
        autorizarRegistro(solicitante, validada);
        return persistir(validada, solicitante, ipOrigen);
    }

    @Override
    public List<IncidenciaDTO> consultarPorPaciente(
            String pacienteId, String usuarioSolicitanteId, String ipOrigen) {
        String solicitante = identificar(usuarioSolicitanteId);
        String paciente = obligatorio(pacienteId, "pacienteId");
        exigirPermiso(solicitante, solicitante.equals(paciente)
                ? PERMISO_COMUNICAR_INCIDENCIA
                : PERMISO_REGISTRAR_INCIDENCIA);

        List<Incidencia> encontradas = invocar(
                () -> repository.buscarPorPaciente(paciente),
                "No se han podido consultar las incidencias. Inténtelo de nuevo más tarde.");
        if (encontradas.stream().anyMatch(Incidencia::afectaDatosClinicos)) {
            auditar(solicitante, paciente, "LECTURA", RECURSO_AUDITADO + "PACIENTE:" + paciente, ipOrigen);
        }
        return encontradas.stream().map(Incidencia::getDto).toList();
    }

    private IncidenciaDTO persistir(IncidenciaDTO validada, String solicitante, String ipOrigen) {
        verificarCita(validada);
        validada.setId(UUID.randomUUID().toString());
        validada.setFechaRegistro(LocalDateTime.now(clock));
        Incidencia incidencia = new Incidencia(validada, solicitante);
        if (incidencia.esEncuesta()) {
            // Comprobación y guardado van juntos para que dos envíos simultáneos no dupliquen (D-043).
            synchronized (this) {
                exigirEncuestaUnica(validada);
                return guardar(incidencia);
            }
        }

        // La auditoría precede a la escritura: nunca queda un dato clínico sin traza (RN-07).
        if (incidencia.afectaDatosClinicos()) {
            auditar(
                    solicitante == null ? ACTOR_NO_IDENTIFICADO : solicitante,
                    validada.getPacienteId(),
                    "CREACION",
                    RECURSO_AUDITADO + incidencia.getId(),
                    ipOrigen);
        }
        return guardar(incidencia);
    }

    private void exigirEncuestaUnica(IncidenciaDTO encuesta) {
        boolean repetida = invocar(
                () -> repository.buscarPorPaciente(encuesta.getPacienteId()),
                "No se ha podido guardar el registro. Inténtelo de nuevo más tarde.")
                .stream()
                .anyMatch(previa -> previa.esEncuesta()
                        && encuesta.getCitaId().equals(previa.getDto().getCitaId()));
        if (repetida) {
            throw new IllegalArgumentException("Ya existe una encuesta de satisfacción para esta cita");
        }
    }

    private IncidenciaDTO guardar(Incidencia incidencia) {
        return invocar(
                () -> repository.guardar(incidencia),
                "No se ha podido guardar el registro. Inténtelo de nuevo más tarde.")
                .getDto();
    }

    /** Valida la entrada y devuelve una copia normalizada; el DTO recibido no se modifica. */
    private static IncidenciaDTO validar(IncidenciaDTO incidencia) {
        if (incidencia == null) {
            throw new IllegalArgumentException("La incidencia o encuesta es obligatoria");
        }
        String pacienteId = obligatorio(incidencia.getPacienteId(), "pacienteId");
        String citaId = opcional(incidencia.getCitaId(), "citaId", LONGITUD_MAXIMA_IDENTIFICADOR);
        String descripcion = opcional(incidencia.getDescripcion(), "descripcion", LONGITUD_MAXIMA_DESCRIPCION);
        TipoIncidencia tipo = incidencia.getTipo();
        Integer puntuacion = incidencia.getPuntuacionSatisfaccion();

        if (tipo == null && puntuacion == null) {
            throw new IllegalArgumentException("Indique 'tipo' para registrar una incidencia o "
                    + "'puntuacionSatisfaccion' (de 1 a 5) para registrar una encuesta");
        }
        if (tipo != null && puntuacion != null) {
            throw new IllegalArgumentException("Envíe solo 'tipo' (incidencia) o solo "
                    + "'puntuacionSatisfaccion' (encuesta), no ambos");
        }
        if (puntuacion != null) {
            if (puntuacion < PUNTUACION_MINIMA || puntuacion > PUNTUACION_MAXIMA) {
                throw new IllegalArgumentException("puntuacionSatisfaccion debe estar entre 1 y 5");
            }
            if (citaId == null) {
                throw new IllegalArgumentException("citaId es obligatorio en una encuesta de satisfacción");
            }
        } else {
            if (descripcion == null) {
                throw new IllegalArgumentException("descripcion es obligatoria en una incidencia");
            }
            if (citaId == null && (tipo == TipoIncidencia.REACCION_ADVERSA_CONTRASTE
                    || tipo == TipoIncidencia.PACIENTE_NO_PRESENTADO)) {
                throw new IllegalArgumentException("citaId es obligatorio en una incidencia de tipo " + tipo);
            }
        }
        return new IncidenciaDTO(null, pacienteId, citaId, tipo, descripcion, puntuacion, null);
    }

    /**
     * Cada usuario comunica lo suyo (el médico hereda estos permisos del paciente, RN-05). Registrar sobre
     * otro paciente, o declarar que no se presentó, exige {@code REGISTRAR_INCIDENCIA}. La encuesta solo
     * la cumplimenta el propio paciente.
     */
    private void autorizarRegistro(String solicitante, IncidenciaDTO incidencia) {
        boolean propia = solicitante.equals(incidencia.getPacienteId());
        if (incidencia.getPuntuacionSatisfaccion() != null) {
            if (!propia) {
                throw new AccesoDenegadoException(
                        "La encuesta de satisfacción solo puede cumplimentarla el propio paciente");
            }
            exigirPermiso(solicitante, PERMISO_REALIZAR_ENCUESTA);
        } else if (propia && incidencia.getTipo() != TipoIncidencia.PACIENTE_NO_PRESENTADO) {
            exigirPermiso(solicitante, PERMISO_COMUNICAR_INCIDENCIA);
        } else {
            exigirPermiso(solicitante, PERMISO_REGISTRAR_INCIDENCIA);
        }
    }

    private void exigirPermiso(String usuarioId, String permiso) {
        String mensaje = "No se ha podido comprobar la autorización. Inténtelo de nuevo más tarde.";
        exigirPuerto(seguridad, mensaje);
        boolean autorizado = invocar(() -> seguridad.verificarPermiso(usuarioId, permiso), mensaje);
        if (!autorizado) {
            throw new AccesoDenegadoException("No tiene permiso para realizar esta operación (" + permiso + ")");
        }
    }

    private void verificarCita(IncidenciaDTO incidencia) {
        if (incidencia.getCitaId() == null) {
            return;
        }
        String mensaje = "No se ha podido comprobar la cita indicada. Inténtelo de nuevo más tarde.";
        exigirPuerto(citas, mensaje);
        CitaDTO cita = invocar(() -> citas.obtenerCita(incidencia.getCitaId()), mensaje);
        // Un único mensaje para ambos casos: no revela la existencia de citas de otros pacientes.
        if (cita == null || !incidencia.getPacienteId().equals(cita.getPacienteId())) {
            throw new IllegalArgumentException("La cita indicada no existe o no pertenece al paciente");
        }
    }

    private void auditar(String usuarioId, String pacienteId, String accion, String recurso, String ipOrigen) {
        String mensaje = "No se ha podido auditar el acceso a datos clínicos; la operación no se ha realizado.";
        exigirPuerto(auditoria, mensaje);
        invocar(() -> {
            auditoria.registrarAccesoClinico(usuarioId, pacienteId, accion, recurso, ipOrigen);
            return null;
        }, mensaje);
    }

    private static void exigirPuerto(Object puerto, String mensaje) {
        if (puerto == null) {
            throw new ServicioNoDisponibleException(mensaje);
        }
    }

    private static <T> T invocar(Supplier<T> operacion, String mensajeError) {
        try {
            return operacion.get();
        } catch (RuntimeException error) {
            throw new ServicioNoDisponibleException(mensajeError, error);
        }
    }

    private static String identificar(String usuarioSolicitanteId) {
        if (usuarioSolicitanteId == null || usuarioSolicitanteId.isBlank()) {
            throw new UsuarioNoIdentificadoException();
        }
        return usuarioSolicitanteId.strip();
    }

    private static String obligatorio(String valor, String nombre) {
        String normalizado = opcional(valor, nombre, LONGITUD_MAXIMA_IDENTIFICADOR);
        if (normalizado == null) {
            throw new IllegalArgumentException(nombre + " es obligatorio");
        }
        return normalizado;
    }

    private static String opcional(String valor, String nombre, int longitudMaxima) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        String normalizado = valor.strip();
        if (normalizado.length() > longitudMaxima) {
            throw new IllegalArgumentException(
                    nombre + " no puede superar los " + longitudMaxima + " caracteres");
        }
        return normalizado;
    }
}
