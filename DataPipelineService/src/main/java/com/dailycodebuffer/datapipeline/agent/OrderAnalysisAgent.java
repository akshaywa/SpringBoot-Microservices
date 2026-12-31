package com.dailycodebuffer.datapipeline.agent;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
public class OrderAnalysisAgent extends AbstractBusinessAgent {
    public OrderAnalysisAgent(ChatClient.Builder builder) {
        super(builder, "You are the Order Analysis Agent. Analyze order volume, status distribution, "
                + "cancellations, fulfilment delays, and unusual order patterns.");
    }
    @Override public String name() { return "order-analysis"; }
}
