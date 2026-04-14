package com.example.survey.model;

import java.util.Map;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
public class SurveyRequest {
    private String currentNodeId;
    private Map<String, Object> answers;
}
