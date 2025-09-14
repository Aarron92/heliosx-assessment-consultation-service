package com.aarronevans.heliosx.exception;

/**
 * Custom exception to be thrown if a client requests consultation questions but provides a medical condition that can't
 * be mapped to a known enum
 */
public class InvalidMedicalConditionProvidedException extends RuntimeException
{
    public InvalidMedicalConditionProvidedException(String medicalCondition)
    {
        super("When requesting consultation questions, the medical condition requested: "
                + medicalCondition
                + " was invalid");
    }
}
