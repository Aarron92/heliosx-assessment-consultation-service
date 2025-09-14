package com.aarronevans.heliosx.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

/**
 * Standard class for error responses, to be returned if something goes wrong
 */
@AllArgsConstructor
@Getter
@Setter
public class ErrorResponse
{
    private String message;
    private int statusCode;
}
