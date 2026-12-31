package com.dailycodebuffer.datapipeline.agent;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
public class PaymentAnalysisAgent extends AbstractBusinessAgent {
    public PaymentAnalysisAgent(ChatClient.Builder builder) {
        super(builder, "You are the Payment Analysis Agent. Analyze payment success/failure patterns, "
                + "refund trends, reconciliation gaps, and payment risks. Never initiate a payment or refund.");
    }
    @Override public String name() { return "payment-analysis"; }
}
