package ma.inpt.mlregistry.exception;

import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // Construction d'une réponse d'erreur
    private ResponseEntity<Map<String, String>> buildError(
            HttpStatus status,
            String error,
            String message) {

        return ResponseEntity.status(status)
                .body(Map.of(
                        "error", error,
                        "message", message
                ));
    }

    // 1. Paramètres URL invalides
    @ExceptionHandler({
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class,
            HandlerMethodValidationException.class,
            ConstraintViolationException.class
    })
    public ResponseEntity<Map<String, String>> handleInvalidParams(
            Exception ex) {

        return buildError(
                HttpStatus.BAD_REQUEST,
                "PARAMS_NOT_VALID",
                "Les paramètres de la requête sont invalides."
        );
    }

    // 2. Corps JSON invalide
    @ExceptionHandler({
            MethodArgumentNotValidException.class,
            HttpMessageNotReadableException.class
    })
    public ResponseEntity<Map<String, String>> handleInvalidBody(
            Exception ex) {

        return buildError(
                HttpStatus.BAD_REQUEST,
                "BODY_NOT_VALID",
                "Le corps de la requête est invalide."
        );
    }

    // 3. Erreurs déclenchées dans les services
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> handleServiceException(
            ResponseStatusException ex) {

        if (ex.getStatusCode().value() == 404) {

            return buildError(
                    HttpStatus.NOT_FOUND,
                    "RESOURCE_NOT_FOUND",
                    "La ressource demandée est introuvable."
            );
        }

        if (ex.getStatusCode().value() == 400) {

            String error = "PARAMS_NOT_VALID".equals(ex.getReason())
                    ? "PARAMS_NOT_VALID"
                    : "BODY_NOT_VALID";

            return buildError(
                    HttpStatus.BAD_REQUEST,
                    error,
                    "Les données fournies sont invalides."
            );
        }

        return handleServerError(ex);
    }

    // 4. Chemin inexistant
    @ExceptionHandler({
            NoResourceFoundException.class,
            NoHandlerFoundException.class
    })
    public ResponseEntity<Map<String, String>> handlePathNotFound(
            Exception ex) {

        return buildError(
                HttpStatus.NOT_FOUND,
                "PATH_NOT_FOUND",
                "Le chemin demandé n'existe pas. Consultez la documentation."
        );
    }

    // 5. Erreur interne du serveur
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleServerError(
            Exception ex) {

        // Conserver les autres erreurs HTTP du framework
        if (ex instanceof ErrorResponse errorResponse
                && errorResponse.getStatusCode().is4xxClientError()) {

            return ResponseEntity
                    .status(errorResponse.getStatusCode())
                    .headers(errorResponse.getHeaders())
                    .body(Map.of(
                            "error", "HTTP_ERROR",
                            "message", "Requête HTTP non prise en charge."
                    ));
        }

        logger.error("Erreur interne du serveur", ex);

        return buildError(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "SERVER_ERROR",
                "Une erreur interne est survenue. Réessayez plus tard."
        );
    }
}