package com.akshay.product.controllerAdvice;

import com.akshay.product.dtos.errors.ErrorDTO;
import com.akshay.product.dtos.errors.ErrorResponse;
import com.akshay.product.exceptions.ProductExceptions;
import com.akshay.product.exceptions.UserExceptions;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.List;

@org.springframework.web.bind.annotation.ControllerAdvice
public class ControllerAdvice {

    @ExceptionHandler(ProductExceptions.class)
    public ResponseEntity<ErrorDTO> productNotFoundExceptionHandler(Exception e){
        ErrorDTO errorDTO = new ErrorDTO();
        errorDTO.setMessage(e.getMessage());

        ResponseEntity<ErrorDTO> response = new ResponseEntity<>(errorDTO, HttpStatus.NOT_FOUND);
        return response;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException exception){
        List<String> errors = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(err -> err.getField() + ": "+ err.getDefaultMessage())
                .toList();

        ErrorResponse response = new ErrorResponse("VALIDATION_FAILED", "Invalid request data", errors);
        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<String> handleConflict() {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body("Product was updated by another user. Please retry.");
    }


    @ExceptionHandler(UserExceptions.class)
    public ResponseEntity<String> handleUserExceptions(Exception e){
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(e.getMessage());
    }
}
