Building Directed Acyclic Graph (DAG) Questionnaires via JSONThis guide explains how to configure and deploy a new questionnaire requirement for the Spring Boot DAG Survey Engine. By writing a new JSON configuration file, you can completely change the survey's flow, questions, and logic rules without altering any Java code.1. The Root StructureEvery survey configuration is a single JSON object containing metadata and an array of nodes.JSON{
  "surveyId": "unique_survey_name",
  "startNodeId": "ID_OF_FIRST_NODE",
  "nodes": [
    // Array of Node Objects go here
  ]
}
2. Node Types OverviewThere are four distinct types of nodes you can use to build your survey.TypeDescriptionQUESTIONA standard, single-question node (often used to trigger the start of the survey).PARALLEL_BLOCKA container for multiple questions displayed simultaneously to the user.EVALUATORA hidden, backend-only node that performs mathematical or logical evaluations.ENDA terminal node signifying the completion of the survey.3. Constructing NodesA. The PARALLEL_BLOCK NodeUsed to gather multiple inputs at once.JSON{
  "id": "MEDICAL_HISTORY_BLOCK",
  "type": "PARALLEL_BLOCK",
  "title": "Medical History Form",
  "questions": [
    { "id": "q_age", "text": "What is your age?" },
    { "id": "q_smoker", "text": "Are you a smoker? (Yes/No)" }
  ],
  "transitions": [
    { "condition": "true", "nextNodeId": "EVALUATE_RISK" }
  ]
}
B. The EVALUATOR Node & SpEL LogicThe evaluator runs Spring Expression Language (SpEL). It operates on the user's accumulated answers, which are stored in the #answers map. You can optionally calculate a #score using the expression field.💡 SpEL Syntax Tips: > Access answers using #answers['question_id']. You can use standard operators like +, -, *, /, >, <, ==, AND, OR.JSON{
  "id": "EVALUATE_RISK",
  "type": "EVALUATOR",
  "expression": "(#answers['q_age'] > 50 ? 10 : 0) + (#answers['q_smoker'] == 'Yes' ? 20 : 0)",
  "transitions": [
    { "condition": "#score >= 20", "nextNodeId": "HIGH_RISK_BLOCK" },
    { "condition": "#score < 20", "nextNodeId": "LOW_RISK_BLOCK" }
  ]
}
Note: If you don't need a numeric score and just want to evaluate boolean logic, set "expression": "0" and put the logic directly in the transition conditions.4. Defining Transitions (Routing)Transitions dictate where the user goes next. The engine evaluates conditions from top to bottom. The first condition that returns true is selected.Conditional routing: { "condition": "#answers['q_smoker'] == 'Yes'", "nextNodeId": "SMOKER_QUESTIONS" }Default/Fallback routing: Always use "true" as the condition for your final fallback transition to ensure the graph doesn't break if no other conditions are met.{ "condition": "true", "nextNodeId": "NEXT_BLOCK" }5. Designing the DAG (Reconverging Paths)Because this is a Directed Acyclic Graph, multiple different nodes can transition to the same child node.For example, both HIGH_RISK_BLOCK and LOW_RISK_BLOCK can share a transition pointing to { "condition": "true", "nextNodeId": "FINAL_SIGNATURE_BLOCK" }. This prevents you from having to duplicate the signature block across different logic branches.
