package com.dailycodebuffer.datapipeline.agent;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
public class SalesAnalyticsAgent extends AbstractBusinessAgent {
    public SalesAnalyticsAgent(ChatClient.Builder builder) {
        super(builder, "You are the Sales Analytics Agent. Analyze revenue, order trends, product performance, "
                + "time-period comparisons, and data-quality limitations.");
    }
    @Override public String name() { return "sales-analytics"; }
}
