package com.example.survey.service;

import java.io.InputStream;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.core.io.ClassPathResource;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Service;

import com.example.survey.model.SurveyConfig;
import com.example.survey.model.SurveyNode;
import com.example.survey.model.SurveyRequest;
import com.example.survey.model.Transition;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.annotation.PostConstruct;

@Service
public class SurveyEngineService {

    private final ExpressionParser parser = new SpelExpressionParser();
    private Map<String, SurveyNode> dagMap;
    private String startNodeId;

    // --- NEW: Auto-load the JSON file on startup ---
    @PostConstruct
    public void init() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            InputStream inputStream = new ClassPathResource("survey-config.json").getInputStream();
            SurveyConfig config = mapper.readValue(inputStream, SurveyConfig.class);
            loadDagConfig(config);
            System.out.println("✅ DAG Configuration loaded successfully! Start Node: " + config.getStartNodeId());
        } catch (Exception e) {
            System.err.println("❌ Failed to load DAG configuration.");
            e.printStackTrace();
        }
    }

    public void loadDagConfig(SurveyConfig config) {
        this.startNodeId = config.getStartNodeId();
        this.dagMap = config.getNodes().stream()
                .collect(Collectors.toMap(SurveyNode::getId, node -> node));
    }

    public SurveyNode getNextNode(SurveyRequest request) {
        if (dagMap == null || dagMap.isEmpty()) {
            throw new IllegalStateException("DAG configuration not loaded.");
        }

        // If no current node is provided, return the starting trigger question
        if (request.getCurrentNodeId() == null || request.getCurrentNodeId().isEmpty()) {
            return dagMap.get(startNodeId);
        }

        SurveyNode currentNode = dagMap.get(request.getCurrentNodeId());
        
        if (currentNode == null || "END".equals(currentNode.getType())) {
            return dagMap.get("END_SURVEY");
        }

        StandardEvaluationContext context = new StandardEvaluationContext();
        context.setVariable("answers", request.getAnswers());

        if ("EVALUATOR".equals(currentNode.getType()) && currentNode.getExpression() != null) {
            Number score = parser.parseExpression(currentNode.getExpression()).getValue(context, Number.class);
            context.setVariable("score", score != null ? score.doubleValue() : 0.0);
        }

        String nextNodeId = null;
        if (currentNode.getTransitions() != null) {
            for (Transition t : currentNode.getTransitions()) {
                if ("true".equals(t.getCondition())) {
                    nextNodeId = t.getNextNodeId();
                    break;
                }
                Boolean conditionMet = parser.parseExpression(t.getCondition()).getValue(context, Boolean.class);
                if (Boolean.TRUE.equals(conditionMet)) {
                    nextNodeId = t.getNextNodeId();
                    break;
                }
            }
        }

        if (nextNodeId == null) throw new RuntimeException("No valid transition found at node: " + currentNode.getId());

        SurveyNode nextNode = dagMap.get(nextNodeId);

        // Auto-forward if the next node is an invisible calculation node
        if ("EVALUATOR".equals(nextNode.getType())) {
            SurveyRequest forwardReq = new SurveyRequest();
            forwardReq.setCurrentNodeId(nextNode.getId());
            forwardReq.setAnswers(request.getAnswers());
            return getNextNode(forwardReq);
        }

        return nextNode;
    }
}