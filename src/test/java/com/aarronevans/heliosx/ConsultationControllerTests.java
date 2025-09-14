package com.aarronevans.heliosx;

import com.aarronevans.heliosx.controller.ConsultationController;
import com.aarronevans.heliosx.entity.ConsultationQuestion;
import com.aarronevans.heliosx.enums.MedicalConditionEnum;
import com.aarronevans.heliosx.exception.ExceptionControllerAdvice;
import com.aarronevans.heliosx.exception.InvalidMedicalConditionProvidedException;
import com.aarronevans.heliosx.request.ConsultationAnswer;
import com.aarronevans.heliosx.request.ConsultationAnswerRequest;
import com.aarronevans.heliosx.response.EligibilityResponse;
import com.aarronevans.heliosx.service.ConsultationAssessmentService;
import com.aarronevans.heliosx.service.ConsultationQuestionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jdk.jfr.Description;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests for the ConsultationController
 */
@ExtendWith(MockitoExtension.class)
public class ConsultationControllerTests
{
    @Mock
    private ConsultationQuestionService consultationQuestionService;

    @Mock
    private ConsultationAssessmentService consultationAssessmentService;

    private MockMvc mockMvc;

    @BeforeEach
    void setup()
    {
        // create a controller with the mocked service
        ConsultationController consultationController =
                new ConsultationController(this.consultationQuestionService, this.consultationAssessmentService);

        // wire up MockMvc to test the controller
        this.mockMvc = MockMvcBuilders.standaloneSetup(consultationController)
                .setControllerAdvice(new ExceptionControllerAdvice())
                .build();
    }

    @Test
    @Description("Test that if you send a request to the GET endpoint, without the medical condition parameter, then it " +
            "will default to returning the questions for the ALLERGY condition")
    void testGetQuestions_NoMedicalConditionProvided() throws Exception
    {
        ConsultationQuestion allergyQuestion = new ConsultationQuestion();
        allergyQuestion.setId(UUID.randomUUID());
        allergyQuestion.setMedicalCondition(MedicalConditionEnum.ALLERGY);
        allergyQuestion.setQuestionText("Do you have allergies?");

        List<ConsultationQuestion> questions = List.of(allergyQuestion);

        Mockito.when(this.consultationQuestionService.getConsultationQuestions(MedicalConditionEnum.ALLERGY))
                .thenReturn(questions);

        this.mockMvc.perform(get("/consultation/questions"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].questionText").value("Do you have allergies?"))
                .andExpect(jsonPath("$[0].medicalCondition").value(MedicalConditionEnum.ALLERGY.toString()));

        // also verify that the service method was called with the ALLERGY medical condition, even though it wasn't
        // provided as a param
        verify(this.consultationQuestionService, times(1))
                .getConsultationQuestions(MedicalConditionEnum.ALLERGY);
    }

    @Test
    @Description("Test that if you send a request to the GET endpoint for questions related to the ALLERGY condition, " +
            "then it return the only the relevant questions")
    void testGetQuestions_AllergyMedicalCondition() throws Exception
    {
        ConsultationQuestion allergyQuestion = new ConsultationQuestion();
        allergyQuestion.setId(UUID.randomUUID());
        allergyQuestion.setMedicalCondition(MedicalConditionEnum.ALLERGY);
        allergyQuestion.setQuestionText("Do you have allergies?");

        List<ConsultationQuestion> questions = List.of(allergyQuestion);

        Mockito.when(this.consultationQuestionService.getConsultationQuestions(MedicalConditionEnum.ALLERGY))
                .thenReturn(questions);

        this.mockMvc.perform(get("/consultation/questions").param("medicalCondition", "ALLERGY"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].questionText").value("Do you have allergies?"))
                .andExpect(jsonPath("$[0].medicalCondition").value(MedicalConditionEnum.ALLERGY.toString()));

        verify(this.consultationQuestionService, times(1))
                .getConsultationQuestions(MedicalConditionEnum.ALLERGY);
    }

    @Test
    @Description("Test that if you send a request to the GET endpoint with an invalid medical condition parameter, " +
            "then an error response will be returned")
    void testGetQuestions_InvalidCondition() throws Exception
    {
        final String invalidParam = "INVALID";
        this.mockMvc.perform(get("/consultation/questions").param("medicalCondition", invalidParam))
                .andExpect(status().is(HttpStatus.UNPROCESSABLE_ENTITY.value()))
                .andExpect(result ->
                        assertInstanceOf(InvalidMedicalConditionProvidedException.class, result.getResolvedException())
                )
                .andExpect(result ->
                        assertEquals("When requesting consultation questions, the medical condition requested: "
                                + invalidParam +
                                " was invalid", Objects.requireNonNull(result.getResolvedException()).getMessage())
                );
    }

    @Test
    @Description("Test that posting consultation answers evaluates eligibility and returns the response")
    void testEvaluateConsultationAnswers() throws Exception
    {
        UUID questionId = UUID.randomUUID();
        ConsultationAnswerRequest request = new ConsultationAnswerRequest(
                MedicalConditionEnum.ALLERGY,
                List.of(new ConsultationAnswer(questionId, "YES"))
        );

        final String disqualifyingReason = "This medication is not suitable for people who answered YES";
        EligibilityResponse mockResponse = new EligibilityResponse(false, List.of(disqualifyingReason));

        Mockito.when(this.consultationAssessmentService.assessCustomerResponses(Mockito.any(ConsultationAnswerRequest.class)))
                .thenReturn(mockResponse);

        this.mockMvc.perform(post("/consultation/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.isEligible").value(false))
                .andExpect(jsonPath("$.disqualifyingReasons.length()").value(1))
                .andExpect(jsonPath("$.disqualifyingReasons[0]").value(disqualifyingReason));

        verify(this.consultationAssessmentService, times(1))
                .assessCustomerResponses(Mockito.any(ConsultationAnswerRequest.class));
    }
}
