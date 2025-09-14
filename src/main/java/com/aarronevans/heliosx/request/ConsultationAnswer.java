package com.aarronevans.heliosx.request;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@AllArgsConstructor
@Getter
public class ConsultationAnswer
{
    UUID questionId;
    String answerProvided;
}
