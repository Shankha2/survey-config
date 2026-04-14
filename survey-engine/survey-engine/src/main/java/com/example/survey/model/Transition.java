package com.example.survey.model;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
public class Transition {
    private String condition;
    private String nextNodeId;
}
