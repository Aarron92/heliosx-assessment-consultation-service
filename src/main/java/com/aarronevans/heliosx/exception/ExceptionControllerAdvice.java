package com.aarronevans.heliosx.exception;

import com.aarronevans.heliosx.response.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Controller advice class that will intercept errors and wrap them up in a standard error response
 *
 * This is a small example of this class, but could be easily expanded for other errors as the program grew
 */
@RestControllerAdvice
public class ExceptionControllerAdvice
{
    @ExceptionHandler(InvalidMedicalConditionProvidedException.class)
    public ResponseEntity<ErrorResponse> handleEligibilityCheck(InvalidMedicalConditionProvidedException exc)
    {
        ErrorResponse response = new ErrorResponse(
                exc.getMessage(),
                HttpStatus.UNPROCESSABLE_ENTITY.value()
        );
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(response);
    }
}
