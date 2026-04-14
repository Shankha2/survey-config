package com.example.survey.model;

import java.util.List;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
public class SurveyNode {
    private String id;
    private String type;
    private String text;
    private String title;
    private String expression;
    private List<Question> questions;
    private List<Transition> transitions;
}
