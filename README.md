# Consultation Service

This project provides a simple implementation of the consultation phase of the 
user journey for the new MedExpress platform, which is intended to assess 
customer eligibility for allergy medication, based on answers they provided 
to medical questions. It provides REST APIs for serving questions to the customer,
as well as receiving those answers and providing an initial assessment. The questions
provided are based on a specific medical condition, with extensibility baked into
the code, so as the service is expanded, it can handle multiple assessments for multiple
medical conditions, not just the initial allergy medication.

When performing the assessment to determine if the customer can be helped or not, the assessment
is based on whether they answered closed questions with an answer that would disqualify them from
treatment (e.g. they are under the age of 18). The service also handles open-ended questions, but 
these are not used in the assessment and would presumably be used by a doctor further along in the
consultation workflow, which is out of scope for this assessment.

This service uses a local JSON file (`src/main/resources/json/example_questions_GET_response.json`) 
to mock the persistence layer of the application, rather than requiring additional 
setup and configuration to spin up a database.

---

## **Table of Contents**

* [Overview](#overview)
* [Technologies](#technologies)
* [Getting Started](#getting-started)
* [Running the Application](#running-the-application)
* [Testing](#testing)
* [Testing the API](#testing-the-api)

---

## **Overview**

The service covers the consultation phase of a typical user journey. 
The intended flow of the program would be something like:

1. UI requests a set of questions to ask the customer, based on a specific condition
2. User answers these questions 
3. The client then sends the answers to this service 
4. This service checks each of the answers and returns a response indicating whether 
the customer is eligible for treatment or not. If the customer is not eligible, a 
list of disqualifying reasons is also provided

---

## **Technologies**

* Java 17 (specifically Amazon Corretto 17.0.16.8.1)
* Spring Boot (3.5.5)
* Spring Web / Spring MVC
* JUnit 5 + Mockito
* Lombok
* Maven

---

## **Getting Started**

1. Clone the repository from git, or download the project:

```bash
  git clone https://github.com/aarron92/consultation-service.git
  cd consultation-service
```

2. Build the project using Maven. You can use the in-built Maven view in an IDE such
as Intellij, or use cmd line commands:

```bash
  mvn clean install
```

3. Run the application, either by running the main class via the Run button, or
using cmd line commands:

```bash
  mvn spring-boot:run
```

> No database setup is required for project. For the sake of simplicity, the project 
> uses a local JSON file to mock a repository response

---

## **Running the Application**

By default, the app runs on **`http://localhost:8080`**.

### **GET - Consultation Questions**

```http
GET /consultation/questions?medicalCondition=ALLERGY
```

**Request Parameter:**

* `medicalCondition` (optional): one of `ALLERGY`, or `MIGRAINE`. 
Defaults to `ALLERGY` if omitted. Others are included more for demonstration purposes to highlight how this service is 
easily extensible beyond the initial implementation of the allergy medication

**Example Response (see the Postman collection below for expanded examples):**

```json
[
  {
    "id": "e57a4180-65aa-42ec-a945-5fd21dec0540",
    "medicalCondition": "ALLERGY",
    "questionText": "Please describe your symptoms",
    "questionType": "OPEN",
    "isMandatory": true
  }
]
```

### **POST - Evaluate Customer Answers**

```http
POST /consultation/evaluate
Content-Type: application/json
```

**Request Body:**

```json
{
  "medicalCondition": "ALLERGY",
  "answers": [
    {
      "questionId": "e57a4180-65aa-42ec-a945-5fd21dec0540",
      "answerProvided": "YES"
    }
  ]
}
```

**Response Body:**

```json
{
  "isEligible": false,
  "disqualifyingReasons": [
    "This medication is not suitable for people under the age of 18"
  ]
}
```

---

## **Testing**

* Unit and service tests use JUnit 5 and Mockito.
* You can run tests individually in an IDE the usual way, or run them with:

```bash
  mvn test
```

* Services are tested to handle multiple positive and negative cases
* Controller endpoints are tested with MockMvc

---

## **Notes / Trade-offs**

* A local JSON file is used to mock persistent storage, to keep this exercise simple.
There is an entity class created to show how questions would be stored in a relational
database such as Postgres
* Each question is also associated with a disqualifying answer that allows this to be
an easily extensible and data-driven application
* Questions are condition-specific, so only relevant questions are returned per 
medical condition. But if no condition is provided, then those relevant to be the
allergy medication are provided as this was the MVP as defined in the assessment details 
* Error handling uses a **`@RestControllerAdvice`** to return clean JSON for exceptions 
such as invalid medical conditions
* There are also additional notes and trade-offs that I've also detailed throughout the
codebase using TODO comments. This allows them to be easily identifiable and also provides
additional context around why certain choices were made


---

## **Testing the API**

I recommend using Postman to interact with this service, however you could also use 
cURL if you prefer. The instructions below will be specific to Postman though

### **1) GET Consultation Questions**


1. Open Postman → New Request → GET
2. URL: `http://localhost:8080/consultation/questions?medicalCondition=ALLERGY`
3. Headers: `Accept: application/json`
4. Send request → You should receive a list of consultation questions for the relevant condition

For the GET request, the `medicalCondition` parameter is optional. If you don't provide it, it
will default to providing the questions for the allergy medication. The local JSON used to 
mock the DB layer also has a question associated with migraines, so you can also test with
a parameter of `MIGRAINE`. Other medical conditions are not yet supported. If you provide
an invalid parameter, then a `412 - Unprocessable Entity` status will be returned, along with
an error message.

An example successful response, with `medicalCondition=ALLERGY` provided as the parameter should
look like:

```json
[
    {
        "id": "d47a4180-65aa-42ec-a945-5fd21dec0539",
        "medicalCondition": "ALLERGY",
        "questionText": "Are you allergic to the Genovian Pear?",
        "questionType": "CLOSED",
        "closedQuestionsOptions": [
            "Yes",
            "No"
        ],
        "disqualifyingAnswer": "No",
        "disqualifyingReason": "This medication is intended only for use in treating allergies to the Genovian Pear",
        "isMandatory": true
    },
    {
        "id": "b693ef3c-9ded-47e4-b905-90d0979c4bcc",
        "medicalCondition": "ALLERGY",
        "questionText": "Are you at least 18 years old?",
        "questionType": "CLOSED",
        "closedQuestionsOptions": [
            "Yes",
            "No"
        ],
        "disqualifyingAnswer": "No",
        "disqualifyingReason": "This medication is not suitable for anyone under the age of 18 years",
        "isMandatory": true
    },
    {
        "id": "5b381f9f-b67d-41be-9f13-0eac2f35c7ef",
        "medicalCondition": "ALLERGY",
        "questionText": "Are you currently pregnant or breastfeeding?",
        "questionType": "CLOSED",
        "closedQuestionsOptions": [
            "Yes",
            "No"
        ],
        "disqualifyingAnswer": "Yes",
        "disqualifyingReason": "This medication is not suitable for women who are pregnant or breastfeeding",
        "isMandatory": true
    },
    {
        "id": "e57a4180-65aa-42ec-a945-5fd21dec0540",
        "medicalCondition": "ALLERGY",
        "questionText": "Please describe the main symptoms of your allergies e.g running nose, dry mouth, difficulty breathing",
        "questionType": "OPEN",
        "closedQuestionsOptions": null,
        "disqualifyingAnswer": null,
        "disqualifyingReason": null,
        "isMandatory": true
    }
]
```

---

### **2) POST Assess Customer Responses**

1. New Request → POST
2. URL: `http://localhost:8080/consultation/evaluate`
3. Headers → `Content-Type: application/json`
4. Provide a request body via: Body → Raw → JSON
5. Send request → Receive JSON response

If you provide answers in which a disqualifying answer was selected, you'll receive a 
response showing that the customer is ineligible for treatment, along with a list of
reasons why. If there was no disqualifying answer, then the response will show the customer
as eligible. Not that question IDs must match those use in the local JSON file that is
mocking the DB layer

#### Example request and response with disqualifying answers:

Request: 
```json
{
  "medicalCondition": "ALLERGY",
  "answers": [
    {
      "questionId": "d47a4180-65aa-42ec-a945-5fd21dec0539",
      "answerProvided": "YES"
    },
    {
      "questionId": "b693ef3c-9ded-47e4-b905-90d0979c4bcc",
      "answerProvided": "NO"
    },
    {
      "questionId": "5b381f9f-b67d-41be-9f13-0eac2f35c7ef",
      "answerProvided": "YES"
    },
    {
      "questionId": "e57a4180-65aa-42ec-a945-5fd21dec0540",
      "answerProvided": "Whenever I eat a pear, I have difficulty swallowing and I get a rash"
    }
  ]
}
```

Response:
```json
{
    "eligible": false,
    "disqualifyingReasons": [
        "This medication is not suitable for anyone under the age of 18 years",
        "This medication is not suitable for women who are pregnant or breastfeeding"
    ]
}
```

#### Example request and response without disqualifying answers:

Request:
```json
{
  "medicalCondition": "ALLERGY",
  "answers": [
    {
      "questionId": "d47a4180-65aa-42ec-a945-5fd21dec0539",
      "answerProvided": "YES"
    },
    {
      "questionId": "b693ef3c-9ded-47e4-b905-90d0979c4bcc",
      "answerProvided": "YES"
    },
    {
      "questionId": "5b381f9f-b67d-41be-9f13-0eac2f35c7ef",
      "answerProvided": "NO"
    },
    {
      "questionId": "e57a4180-65aa-42ec-a945-5fd21dec0540",
      "answerProvided": "Whenever I eat a pear, I have difficulty swallowing and I get a rash"
    }
  ]
}
```

Response:
```json
{
    "eligible": true,
    "disqualifyingReasons": []
}
```