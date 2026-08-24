package com.smartlab.core.domain;

public enum PriorityClass {
    LIVE_CLASS_DEMO(100),
    RESEARCH(75),
    STUDENT_PROJECT(50),
    SELF_STUDY(25);

    private final int weight;

    PriorityClass(int weight) {
        this.weight = weight;
    }

    public int weight() {
        return weight;
    }
}
