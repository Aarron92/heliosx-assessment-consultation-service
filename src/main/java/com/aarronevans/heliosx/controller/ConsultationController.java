package com.aarronevans.heliosx.controller;

import com.aarronevans.heliosx.entity.ConsultationQuestion;
import com.aarronevans.heliosx.enums.MedicalConditionEnum;
import com.aarronevans.heliosx.exception.InvalidMedicalConditionProvidedException;
import com.aarronevans.heliosx.request.ConsultationAnswerRequest;
import com.aarronevans.heliosx.response.EligibilityResponse;
import com.aarronevans.heliosx.service.ConsultationAssessmentService;
import com.aarronevans.heliosx.service.ConsultationQuestionService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller class intended to serve questions that are to be asked to the customer via an online questionnaire
 */
@RestController
@RequestMapping("/consultation")
public class ConsultationController
{
    private final ConsultationQuestionService consultationQuestionService;
    private final ConsultationAssessmentService consultationAssessmentService;

    /**
     * Inject the necessary services via constructor injection
     */
    public ConsultationController(
            ConsultationQuestionService consultationQuestionService,
            ConsultationAssessmentService consultationAssessmentService)
    {
        this.consultationQuestionService = consultationQuestionService;
        this.consultationAssessmentService = consultationAssessmentService;
    }

    /**
     * Retrieve questions need for a consultation on a specific medical condition. Current requirements only need to
     * return questions for a set condition defined in the assessment details (i.e. allergies) , but this approach has
     * extensibility baked in with just a small change, so if this expands, it can handle a range of conditions easily.
     * All the UI/client would need to do extra when calling this service is also provide the parameter when calling
     * this endpoint. Since the MVP is also just for allergy medication, I've made it so if no medicalCondition is
     * provided then it will default to the questions for the allergy medication
     *
     * TODO: Could also make the response for this some kind of dedicated response object, but thought this was simple
     *  enough to leave as is for the assessment program
     */
    @GetMapping(
            value = "/questions",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<List<ConsultationQuestion>> getConsultationQuestions(
            @RequestParam(value = "medicalCondition", required = false) String medicalConditionParam)
    {
        try
        {
            // default to the ALLERGY questions if param is not provided
            MedicalConditionEnum medicalConditionEnum =
                    medicalConditionParam == null
                            ? MedicalConditionEnum.ALLERGY
                            : MedicalConditionEnum.valueOf(medicalConditionParam.toUpperCase());

            List<ConsultationQuestion> questions =
                    this.consultationQuestionService.getConsultationQuestions(medicalConditionEnum);

            // wrapping the data in a ResponseEntity allows for greater flexibility in using different headers, body or
            // status codes, should that be required in the future
            return ResponseEntity.ok(questions);
        }
        catch (IllegalArgumentException ex)
        {
            // this will be caught and wrapped in an error response by the ExceptionControllerAdvice class
            throw new InvalidMedicalConditionProvidedException(medicalConditionParam);
        }
    }

    /**
     * Process the answers that will be returned from the UI after the customer has answered them
     */
    @PostMapping(value = "/evaluate",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<EligibilityResponse> getConsultationQuestions(@RequestBody ConsultationAnswerRequest consultationAnswerRequest)
    {
        EligibilityResponse eligibilityResponse =
                this.consultationAssessmentService.assessCustomerResponses(consultationAnswerRequest);

        // even if the customer isn't eligible, that's still a valid state so we use standard OK response rather than
        // throwing an error or anything like that
        return ResponseEntity.ok(eligibilityResponse);
    }
}