package com.aarronevans.heliosx;

import com.aarronevans.heliosx.entity.ConsultationQuestion;
import com.aarronevans.heliosx.enums.MedicalConditionEnum;
import com.aarronevans.heliosx.repository.ConsultationQuestionRepository;
import com.aarronevans.heliosx.request.ConsultationAnswer;
import com.aarronevans.heliosx.request.ConsultationAnswerRequest;
import com.aarronevans.heliosx.response.EligibilityResponse;
import com.aarronevans.heliosx.service.ConsultationAssessmentService;
import jdk.jfr.Description;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * Tests for the ConsultationAssessmentService
 */
@ExtendWith(MockitoExtension.class)
public class ConsultationAssessmentServiceTests
{
    @Mock
    private ConsultationQuestionRepository consultationQuestionRepository;

    @InjectMocks
    private ConsultationAssessmentService consultationAssessmentService;

    @Test
    @Description("Test that if the customer did not answer in a way that would disqualify them from treatment, then a " +
            "response highlighting them as eligible will be returned")
    void testCustomerEligibility_Eligible()
    {
        ConsultationQuestion pregnancyQuestion = new ConsultationQuestion();
        UUID questionId = UUID.randomUUID();
        pregnancyQuestion.setId(questionId);
        pregnancyQuestion.setMedicalCondition(MedicalConditionEnum.ALLERGY);
        pregnancyQuestion.setQuestionText("Are you pregnant or breastfeeding?");
        pregnancyQuestion.setDisqualifyingAnswer("YES");
        pregnancyQuestion.setDisqualifyingReason("This medication is not suitable for people who are pregnant or breastfeeding");

        when(consultationQuestionRepository.findAllByMedicalCondition(MedicalConditionEnum.ALLERGY))
                .thenReturn(List.of(pregnancyQuestion));

        ConsultationAnswer answer = new ConsultationAnswer(questionId, "NO");
        ConsultationAnswerRequest answerRequest =
                new ConsultationAnswerRequest(MedicalConditionEnum.ALLERGY, List.of(answer));

        EligibilityResponse response = this.consultationAssessmentService.assessCustomerResponses(answerRequest);

        assertTrue(response.isEligible());
        assertTrue(response.getDisqualifyingReasons().isEmpty());
    }

    @Test
    @Description("Test that if the customer answers in a way that would disqualify them from treatment, then a " +
            "response highlighting them as ineligible will be returned, along with information on the disqualifying " +
            "answer")
    void testCustomerEligibility_IneligibleDueToDisqualifyingAnswer()
    {
        final String disqualificationReason = "This medication is not suitable for people who are pregnant or breastfeeding";

        ConsultationQuestion pregnancyQuestion = new ConsultationQuestion();
        UUID questionId = UUID.randomUUID();
        pregnancyQuestion.setId(questionId);
        pregnancyQuestion.setMedicalCondition(MedicalConditionEnum.ALLERGY);
        pregnancyQuestion.setQuestionText("Are you pregnant or breastfeeding?");
        pregnancyQuestion.setDisqualifyingAnswer("YES");
        pregnancyQuestion.setDisqualifyingReason(disqualificationReason);

        when(consultationQuestionRepository.findAllByMedicalCondition(MedicalConditionEnum.ALLERGY))
                .thenReturn(List.of(pregnancyQuestion));

        ConsultationAnswer answer = new ConsultationAnswer(questionId, "YES");
        ConsultationAnswerRequest answerRequest =
                new ConsultationAnswerRequest(MedicalConditionEnum.ALLERGY, List.of(answer));

        EligibilityResponse response = this.consultationAssessmentService.assessCustomerResponses(answerRequest);

        assertFalse(response.isEligible());
        assertEquals(1, response.getDisqualifyingReasons().size());
        assertEquals(disqualificationReason, response.getDisqualifyingReasons().get(0));
    }

    @Test
    @Description("Test that if the customer answers in a way that would disqualify them from treatment due to several " +
            "reasons, then a response highlighting them as ineligible will be returned, along with information on the " +
            "disqualifying answers")
    void testCustomerEligibility_IneligibleDueToMultipleDisqualifyingAnswer()
    {
        final String pregnancyDisqualificationReason = "This medication is not suitable for people who are pregnant or breastfeeding";
        final String ageDisqualificationReason = "This medication is not suitable for people under the age of 18";

        ConsultationQuestion pregnancyQuestion = new ConsultationQuestion();
        UUID pregnancyQuestionId = UUID.randomUUID();
        pregnancyQuestion.setId(pregnancyQuestionId);
        pregnancyQuestion.setMedicalCondition(MedicalConditionEnum.ALLERGY);
        pregnancyQuestion.setQuestionText("Are you pregnant or breastfeeding?");
        pregnancyQuestion.setDisqualifyingAnswer("YES");
        pregnancyQuestion.setDisqualifyingReason(pregnancyDisqualificationReason);

        ConsultationQuestion ageQuestion = new ConsultationQuestion();
        UUID ageQuestionId = UUID.randomUUID();
        ageQuestion.setId(ageQuestionId);
        ageQuestion.setMedicalCondition(MedicalConditionEnum.ALLERGY);
        ageQuestion.setQuestionText("Are you over the age of 18?");
        ageQuestion.setDisqualifyingAnswer("NO");
        ageQuestion.setDisqualifyingReason(ageDisqualificationReason);

        when(this.consultationQuestionRepository.findAllByMedicalCondition(MedicalConditionEnum.ALLERGY))
                .thenReturn(List.of(pregnancyQuestion, ageQuestion));

        ConsultationAnswer pregnancyAnswer = new ConsultationAnswer(pregnancyQuestionId, "YES");
        ConsultationAnswer ageAnswer = new ConsultationAnswer(ageQuestionId, "NO");

        ConsultationAnswerRequest answerRequest =
                new ConsultationAnswerRequest(MedicalConditionEnum.ALLERGY, List.of(pregnancyAnswer, ageAnswer));

        EligibilityResponse response = this.consultationAssessmentService.assessCustomerResponses(answerRequest);

        assertFalse(response.isEligible());
        assertEquals(2, response.getDisqualifyingReasons().size());
        assertTrue(response.getDisqualifyingReasons().contains(pregnancyDisqualificationReason));
        assertTrue(response.getDisqualifyingReasons().contains(ageDisqualificationReason));
    }
}
