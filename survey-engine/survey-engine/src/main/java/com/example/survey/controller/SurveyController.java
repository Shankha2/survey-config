package com.example.survey.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.survey.model.SurveyNode;
import com.example.survey.model.SurveyRequest;
import com.example.survey.service.SurveyEngineService;

@RestController
@RequestMapping("/api/survey")
public class SurveyController {

    @Autowired
    private SurveyEngineService surveyEngineService;

    @PostMapping("/next")
    public ResponseEntity<SurveyNode> processNextStep(@RequestBody SurveyRequest request) {
        SurveyNode nextQuestions = surveyEngineService.getNextNode(request);
        
        // Strip backend logic
       
       // nextQuestions.setTransitions(new ArrayList<>());
       // nextQuestions.setExpression(new ArrayList<>());
        
        return ResponseEntity.ok(nextQuestions);
    }
}
