package com.aarronevans.heliosx;

import com.aarronevans.heliosx.enums.MedicalConditionEnum;
import com.aarronevans.heliosx.repository.ConsultationQuestionRepository;
import com.aarronevans.heliosx.service.ConsultationQuestionService;
import jakarta.annotation.security.RunAs;
import jdk.jfr.Description;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Tests for the ConsultationQuestionService
 *
 * This is quite a basic test as the service is very simple and essential just calls the repo directly and returns the
 * result, without doing much else
 */
@ExtendWith(MockitoExtension.class)
public class ConsultationQuestionServiceTests
{
    @Mock
    private ConsultationQuestionRepository consultationQuestionRepository;

    @InjectMocks
    private ConsultationQuestionService consultationQuestionService;

    @Test
    @Description("Test that the service method correctly calls the repository")
    void testGetConsultationQuestions_CallsRepository()
    {
        this.consultationQuestionService.getConsultationQuestions(MedicalConditionEnum.ALLERGY);

        verify(this.consultationQuestionRepository, times(1)).
                findAllByMedicalCondition(MedicalConditionEnum.ALLERGY);
    }
}
