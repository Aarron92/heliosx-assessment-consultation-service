package com.aarronevans.heliosx.enums;

/**
 * Enum type to differentiate between open and closed questions
 *
 * Open questions are those that can be answered with a free text field that allows the customer to enter anything they
 * wish (with some restrictions, if applicable)
 *
 * Closed questions are those that must be answered with specified answers (e.g. YES or NO)
 */
public enum QuestionTypeEnum
{
    OPEN,
    CLOSED
}
