package com.aarronevans.heliosx.service;

import com.aarronevans.heliosx.entity.ConsultationQuestion;
import com.aarronevans.heliosx.enums.MedicalConditionEnum;
import com.aarronevans.heliosx.repository.ConsultationQuestionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service handling retrieving questions
 */
@Service
public class ConsultationQuestionService
{
    private final ConsultationQuestionRepository consultationQuestionRepository;

    /**
     * Inject the repository with constructor injection
     */
    public ConsultationQuestionService(ConsultationQuestionRepository consultationQuestionRepository)
    {
        this.consultationQuestionRepository = consultationQuestionRepository;
    }

    /**
     * Return a list of all questions relevant to a particular medical condition
     */
    public List<ConsultationQuestion> getConsultationQuestions(MedicalConditionEnum medicalCondition)
    {
        return this.consultationQuestionRepository.findAllByMedicalCondition(medicalCondition);
    }
}
