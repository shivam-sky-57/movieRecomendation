package com.cinematch.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "cinematch.ranking")
public class RankingConfig {

    private double vectorWeight = 0.7;
    private double preferenceWeight = 0.3;

    public double getVectorWeight() { return vectorWeight; }
    public void setVectorWeight(double vectorWeight) { this.vectorWeight = vectorWeight; }

    public double getPreferenceWeight() { return preferenceWeight; }
    public void setPreferenceWeight(double preferenceWeight) { this.preferenceWeight = preferenceWeight; }
}
