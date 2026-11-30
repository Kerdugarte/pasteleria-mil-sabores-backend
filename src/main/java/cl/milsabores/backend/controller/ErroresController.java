package cl.milsabores.backend.controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.Map;
@RestControllerAdvice
public class ErroresController {
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<?> negocio(ResponseStatusException error) {
        return ResponseEntity.status(error.getStatusCode()).body(Map.of("message",error.getReason()==null?"No se pudo realizar la operación":error.getReason()));
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> validar(MethodArgumentNotValidException error) {
        return ResponseEntity.badRequest().body(Map.of("message","Revisa los campos: "+error.getBindingResult().getFieldErrors().stream().map(e -> e.getField()+" "+e.getDefaultMessage()).distinct().collect(java.util.stream.Collectors.joining(", "))));
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> relacionado() {
        return ResponseEntity.status(409).body(Map.of("message","El registro está duplicado o tiene datos relacionados"));
    }
}
