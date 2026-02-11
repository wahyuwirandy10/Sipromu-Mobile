package com.yuyustore.sipromu.model;

public class RekomendasiModel {
    private String antecedent;
    private String consequent;
    private double confidence;
    private double lift;

    public RekomendasiModel(String antecedent, String consequent, double confidence, double lift) {
        this.antecedent = antecedent;
        this.consequent = consequent;
        this.confidence = confidence;
        this.lift = lift;
    }

    public String getAntecedent() { return antecedent; }
    public String getConsequent() { return consequent; }
    public double getConfidence() { return confidence; }
    public double getLift() { return lift; }
}
