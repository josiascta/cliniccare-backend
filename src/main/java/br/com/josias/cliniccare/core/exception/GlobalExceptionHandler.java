package br.com.josias.cliniccare.core.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.nio.file.AccessDeniedException;
import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler
    public ResponseEntity<ErroDTO> tratarRegraDeNegocio(RegraDeNegocioException ex){

        ErroDTO erro = new ErroDTO(
                HttpStatus.BAD_REQUEST.value(),
                ex.getMessage(),
                LocalDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erro);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErroDTO> tratarParametroAusente(MissingServletRequestParameterException ex) {

        ErroDTO erro = new ErroDTO(
                HttpStatus.BAD_REQUEST.value(),
                "O parâmetro obrigatório na URL está faltando: " + ex.getParameterName(),
                LocalDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erro);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroDTO> tratarErrosDeValidacao(MethodArgumentNotValidException ex) {

        FieldError erroDoCampo = ex.getBindingResult().getFieldError();
        String mensagem = erroDoCampo != null ? erroDoCampo.getDefaultMessage() : "Erro de validação";

        ErroDTO erro = new ErroDTO(
                HttpStatus.UNPROCESSABLE_CONTENT.value(),
                mensagem,
                LocalDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).body(erro);
    }

    @ExceptionHandler
    public ResponseEntity<ErroDTO> acessoRecusado(AccessDeniedException ex) {

        ErroDTO erro = new ErroDTO(
                HttpStatus.FORBIDDEN.value(),
                ex.getMessage(),
                LocalDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(erro);
    }

    @ExceptionHandler
    public ResponseEntity<ErroDTO> loginInvalido(BadCredentialsException ex) {

        ErroDTO erro = new ErroDTO(
                HttpStatus.UNAUTHORIZED.value(),
                ex.getMessage(),
                LocalDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(erro);
    }
}
