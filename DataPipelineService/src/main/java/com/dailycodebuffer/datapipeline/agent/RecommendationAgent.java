package com.dailycodebuffer.datapipeline.agent;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
public class RecommendationAgent extends AbstractBusinessAgent {
    public RecommendationAgent(ChatClient.Builder builder) {
        super(builder, "You are the Recommendation Agent. Convert supplied business findings into prioritized, "
                + "measurable recommendations. Separate evidence from assumptions.");
    }
    @Override public String name() { return "recommendation"; }
}
