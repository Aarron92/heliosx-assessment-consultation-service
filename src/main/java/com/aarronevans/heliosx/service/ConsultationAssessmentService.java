package com.aarronevans.heliosx.service;

import com.aarronevans.heliosx.entity.ConsultationQuestion;
import com.aarronevans.heliosx.repository.ConsultationQuestionRepository;
import com.aarronevans.heliosx.request.ConsultationAnswerRequest;
import com.aarronevans.heliosx.request.ConsultationAnswer;
import com.aarronevans.heliosx.response.EligibilityResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service responsible for assessing whether we are able to help a customer based on their consultation answers
 */
@Service
public class ConsultationAssessmentService
{
    private final ConsultationQuestionRepository consultationQuestionRepository;

    /**
     * Inject the relevant repository via constructor injection
     */
    public ConsultationAssessmentService(ConsultationQuestionRepository consultationQuestionRepository)
    {
        this.consultationQuestionRepository = consultationQuestionRepository;
    }

    /**
     * Assess whether we are likely to help the customer based on the questions they provided. By storing questions
     * with answers that flag the customer as ineligible, it makes this method much more easily extensible as there
     * doesn't need to be special case logic for checking every question differently
     *
     * TODO: I did think about maybe providing the question and it's disqualifying answer in the actual
     *  ConsultationAnswerRequest so that we wouldn't need to do a look up of the questions here. But ultimately decided
     *  against it because now we keep the back-end as the single source of truth (questions, answers and the rules around
     *  them live here). Also means it's more secure because clients can't spoof disqualifying answer, and also makes
     *  it easy to update answers with potentially breaking clients
     */
    public EligibilityResponse assessCustomerResponses(ConsultationAnswerRequest consultationAnswerRequest)
    {
        // look up the relevant questions that are asked based on the medical condition
        List<ConsultationQuestion> questionsAsked =
                this.consultationQuestionRepository.findAllByMedicalCondition(consultationAnswerRequest.getMedicalCondition());

        List<String> disqualifyingReasons = new ArrayList<>();

        // Build a map of questions for quick lookup against the answers
        Map<UUID, ConsultationQuestion> questionMap = questionsAsked.stream()
                .collect(Collectors.toMap(ConsultationQuestion::getId, q -> q));

        // Loop through answers and check if there is a disqualifying answer
        for (ConsultationAnswer answer : consultationAnswerRequest.getAnswers())
        {
            ConsultationQuestion question = questionMap.get(answer.getQuestionId());

            // TODO: I would also add some extra custom exceptions here for handling erroneous questions e.g.
            //  unexpected ID or a question with a missing answer. These would then get caught and wrapped as an error
            //  response by the ExceptionControllerAdvice. I've left these out for brevity and with the assumption that
            //  the UI client would also have some precautions in place e.g. don't allow the user to submit the answers
            //  if they haven't answered all mandatory fields

            String disqualifyingAnswer = question.getDisqualifyingAnswer();
            if (disqualifyingAnswer != null && disqualifyingAnswer.equalsIgnoreCase(answer.getAnswerProvided()))
            {
                // we could just break early here as soon as answer is found that would disqualify a customer, but
                // doing it this way would allow the system to return a response to the customer that gives them all the
                // details about why a particular medication might not be suitable for them, improving customer experience
                disqualifyingReasons.add(question.getDisqualifyingReason());
            }
        }

        // TODO: As part of this program, the next step would be to persist the answers and customer information in the
        //  DB so that we have it on record and can look it up in the future, for use by the doctor reviewing the case.
        //  But I deemed this to be out of scope for the assessment

        // if the list of disqualifying reasons is empty, then they are eligible
        boolean isTheCustomerEligible = disqualifyingReasons.isEmpty();
        return new EligibilityResponse(isTheCustomerEligible, disqualifyingReasons);
    }
}
