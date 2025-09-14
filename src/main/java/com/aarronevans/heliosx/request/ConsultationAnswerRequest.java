package com.aarronevans.heliosx.request;

import com.aarronevans.heliosx.enums.MedicalConditionEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/**
 * Request body for the answer that a customer provides as part of their consultation
 */
@AllArgsConstructor
@Getter
public class ConsultationAnswerRequest
{
    private MedicalConditionEnum medicalCondition;
    private List<ConsultationAnswer> answers;
}
