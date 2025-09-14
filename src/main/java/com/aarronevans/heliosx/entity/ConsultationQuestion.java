package com.aarronevans.heliosx.entity;

import com.aarronevans.heliosx.enums.MedicalConditionEnum;
import com.aarronevans.heliosx.enums.QuestionTypeEnum;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

/**
 * Representation of questions that would be stored in the database
 *
 * In this example assessment, I'm not actually using a persistent storage, this class is more to demonstrate what it
 * would look like
 */
@Entity
@Table(name = "consultation_questions")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ConsultationQuestion
{
    /**
     * Primary key of the entry in the DB - also used to relate an answer back to the question that was asked
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false)
    private UUID id;

    /**
     * The condition to which a question is relevant - not all medical questions are needed for every condition
     */
    @Column(name = "medical_condition", nullable = false)
    @Enumerated(EnumType.STRING)
    private MedicalConditionEnum medicalCondition;

    /**
     * The text of the question to be asked
     */
    @Column(name = "question_text", nullable = false)
    private String questionText;

    /**
     * Whether this is an open or closed question (i.e. can you provide any response, or are there a fixed number of
     * answer options)
     */
    @Column(name = "question_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private QuestionTypeEnum questionType;

    /**
     * For closed questions, the possible answers that can be selected
     *
     * Not all questions have a selection of fixed options to answer with, so this is a nullable column
     */
    @Column(name = "closed_question_answers", nullable = true)
    private List<String> closedQuestionsOptions;

    /**
     * The answer for a closed question that would disqualify a peron from being eligible to be prescribed medication
     * e.g. if they are under the age of 18
     *
     * This is not applicable to open questions, so is a nullable field
     *
     * Currently using a String, the same as for closedQuestionsOptions but this could be expanded to a separate object
     * with more detail in the future if needed
     */
    @Column(name = "disqualifying_answer", nullable = true)
    private String disqualifyingAnswer;

    /**
     * Message to return if a person answers with a response that disqualifies them from being prescribed medicine
     */
    @Column(name = "disqualifying_reason", nullable = true)
    private String disqualifyingReason;

    /**
     * Whether a question is mandatory or not. Mandatory questions must be answered before the consultation questions
     * can be submitted from the UI
     *
     * Needs the additional JsonProperty annotation to get Lombok to play nice with JSON serialisation for booleans
     */
    @Column(name = "is_mandatory", nullable = false)
    @JsonProperty("isMandatory")
    private boolean isMandatory;
}
