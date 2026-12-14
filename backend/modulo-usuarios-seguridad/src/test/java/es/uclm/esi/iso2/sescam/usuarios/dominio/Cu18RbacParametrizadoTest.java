package es.uclm.esi.iso2.sescam.usuarios.dominio;

import es.uclm.esi.iso2.sescam.common.dto.UsuarioDTO;
import es.uclm.esi.iso2.sescam.common.enums.RolUsuario;
import es.uclm.esi.iso2.sescam.usuarios.persistencia.PacienteRepositoryInMemory;
import es.uclm.esi.iso2.sescam.usuarios.persistencia.UsuarioRepositoryInMemory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Pruebas de caja negra de CU-18 (RBAC con herencia médica RN-05) sobre
 * {@link UsuariosSeguridadService#verificarPermiso(String, String)}.
 *
 * <p>Los casos salen de {@code /cu18-casos.csv}, diseñado por clases de equivalencia,
 * valores límite y conjetura de errores:</p>
 * <ul>
 *   <li>{@code CU18-01}..{@code CU18-20}: pairwise sobre las clases válidas
 *       (rol × categoría de la acción × forma de identificar al usuario × formato de la acción).</li>
 *   <li>{@code CU18-21}..{@code CU18-30}: each use de los valores inválidos y límite, uno por caso,
 *       sobre la base válida {@code MEDICO} activo + {@code CONSULTAR_CITA}.</li>
 *   <li>{@code CU18-31}..{@code CU18-37}: conjetura de errores y valores límite adicionales.</li>
 * </ul>
 *
 * <p>Cada caso parte de un repositorio en memoria con un único usuario ({@value #ID_USUARIO} /
 * {@value #USERNAME}) cuyo rol y estado vienen del CSV. La columna {@code usuarioId} es el texto
 * exacto que recibe el método.</p>
 */
@DisplayName("CU-18 · verificarPermiso por clases de equivalencia, valores límite y pairwise/each use (CSV)")
class Cu18RbacParametrizadoTest {

    private static final String ID_USUARIO = "USU-CU18";
    private static final String USERNAME = "usuario.cu18";

    /** Estado del servicio: con o sin {@code IUsuarioRepository} inyectado. */
    enum Repositorio { CONFIGURADO, NO_CONFIGURADO }

    /** Resultado observable de {@code verificarPermiso}. */
    enum Resultado { PERMITIDO, DENEGADO, EXCEPCION }

    @ParameterizedTest(name = "{0}")
    @CsvFileSource(resources = "/cu18-casos.csv", numLinesToSkip = 1, nullValues = "NULL")
    void verificarPermisoSegunCsv(String id,
                                  Repositorio repositorio,
                                  RolUsuario rol,
                                  boolean activo,
                                  String usuarioId,
                                  String accion,
                                  Resultado resultadoEsperado) {
        UsuariosSeguridadService servicio = crearServicio(repositorio, rol, activo);

        Resultado obtenido;
        try {
            obtenido = servicio.verificarPermiso(usuarioId, accion) ? Resultado.PERMITIDO : Resultado.DENEGADO;
        } catch (UnsupportedOperationException e) {
            obtenido = Resultado.EXCEPCION;
        }

        assertEquals(resultadoEsperado, obtenido,
                id + ": rol=" + rol + ", activo=" + activo
                        + ", usuarioId=[" + usuarioId + "], accion=[" + accion + "]");
    }

    private static UsuariosSeguridadService crearServicio(Repositorio repositorio, RolUsuario rol, boolean activo) {
        if (repositorio == Repositorio.NO_CONFIGURADO) {
            // Servicio montado solo para CU-12 (pacientes): no puede resolver RBAC.
            return new UsuariosSeguridadService(new PacienteRepositoryInMemory());
        }
        UsuarioRepositoryInMemory usuarios = new UsuarioRepositoryInMemory();
        usuarios.guardar(new UsuarioDTO(ID_USUARIO, USERNAME, "Usuaria", "De Prueba", null, rol, activo));
        return new UsuariosSeguridadService(usuarios);
    }
}
