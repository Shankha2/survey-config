package com.example.survey.model;

import java.util.List;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
public class SurveyConfig {
    private String surveyId;
    private String startNodeId;
    private List<SurveyNode> nodes;
}
