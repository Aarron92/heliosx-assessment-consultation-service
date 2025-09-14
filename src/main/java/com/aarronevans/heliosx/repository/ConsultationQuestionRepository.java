package com.aarronevans.heliosx.repository;

import com.aarronevans.heliosx.entity.ConsultationQuestion;
import com.aarronevans.heliosx.enums.MedicalConditionEnum;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/**
 * Repository to access ConsultationQuestion objects in the DB
 *
 * TODO: Note that there is no DB used in this program, to keep it simple for the assessment. So instead, it just takes
 *  a locally saved JSON file and serialises it to an example object. In a real-world project, this repo would be an
 *  interface that extends JpaRepository (which I've shown below, but commented out) and it then it would just use
 *  standard JPA query methods to access data as needed
 */
@Repository
// public interface ConsultationQuestionRepository extends JpaRepository<ConsultationQuestion, UUID>
public class ConsultationQuestionRepository
{
    private List<ConsultationQuestion> questions;

    public ConsultationQuestionRepository()
    {
        loadQuestionsFromJson();
    }

    private void loadQuestionsFromJson()
    {
        ObjectMapper mapper = new ObjectMapper();
        TypeReference<List<ConsultationQuestion>> typeRef = new TypeReference<>() {};
        InputStream inputStream =
                getClass().getResourceAsStream("/json/example_questions_GET_response.json");

        try
        {
            questions = mapper.readValue(inputStream, typeRef);
        }
        catch (IOException e)
        {
            throw new RuntimeException("Failed to load consultation questions from JSON", e);
        }
    }

    public List<ConsultationQuestion> findAllByMedicalCondition(MedicalConditionEnum medicalCondition) {
        return questions.stream()
                .filter(q -> q.getMedicalCondition() == medicalCondition)
                .toList();
    }
}
