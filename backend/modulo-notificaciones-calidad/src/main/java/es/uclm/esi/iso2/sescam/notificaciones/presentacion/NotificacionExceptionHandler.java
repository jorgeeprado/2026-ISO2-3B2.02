package es.uclm.esi.iso2.sescam.notificaciones.presentacion;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import es.uclm.esi.iso2.sescam.notificaciones.dominio.AccesoDenegadoException;
import es.uclm.esi.iso2.sescam.notificaciones.dominio.NotificacionDispatchException;
import es.uclm.esi.iso2.sescam.notificaciones.dominio.NotificacionNoEncontradaException;
import es.uclm.esi.iso2.sescam.notificaciones.dominio.UsuarioNoIdentificadoException;
import java.util.Arrays;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = NotificacionController.class)
public class NotificacionExceptionHandler {

    @ExceptionHandler(NotificacionNoEncontradaException.class)
    public ResponseEntity<Map<String, String>> notificacionNoEncontrada(
            NotificacionNoEncontradaException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", exception.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> argumentoInvalido(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(Map.of("error", exception.getMessage()));
    }

    /** Cuerpo ausente, JSON mal formado o valor fuera de un enumerado (RNF-08). */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> cuerpoIlegible(HttpMessageNotReadableException exception) {
        String mensaje = "El cuerpo de la petición falta, no es un JSON válido o contiene un valor no admitido";
        if (exception.getCause() instanceof InvalidFormatException formato
                && formato.getTargetType() != null && formato.getTargetType().isEnum()) {
            mensaje += ". Valores válidos: " + Arrays.toString(formato.getTargetType().getEnumConstants());
        }
        return ResponseEntity.badRequest().body(Map.of("error", mensaje));
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Map<String, String>> parametroAusente(
            MissingServletRequestParameterException exception) {
        return ResponseEntity.badRequest().body(Map.of(
                "error", "Falta el parámetro obligatorio '" + exception.getParameterName() + "'"));
    }

    @ExceptionHandler(UsuarioNoIdentificadoException.class)
    public ResponseEntity<Map<String, String>> usuarioNoIdentificado(UsuarioNoIdentificadoException exception) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", exception.getMessage()));
    }

    @ExceptionHandler(AccesoDenegadoException.class)
    public ResponseEntity<Map<String, String>> accesoDenegado(AccesoDenegadoException exception) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("error", exception.getMessage()));
    }

    /**
     * Algún canal no entregó la notificación: queda persistida como PARCIAL o FALLIDA (D-009).
     */
    @ExceptionHandler(NotificacionDispatchException.class)
    public ResponseEntity<Map<String, String>> despachoFallido(NotificacionDispatchException exception) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(Map.of(
                "error", exception.getMessage(),
                "notificacionId", exception.getNotificacionId(),
                "estadoEnvio", exception.getEstadoEnvio().name()));
    }

    /**
     * No hay canales de notificación configurados en la aplicación integradora (D-010), o no está
     * disponible el repositorio o un puerto necesario para CU-04 (D-042).
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> servicioNoDisponible(IllegalStateException exception) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("error", exception.getMessage()));
    }
}
