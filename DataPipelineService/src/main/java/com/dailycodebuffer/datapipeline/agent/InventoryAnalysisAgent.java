package com.dailycodebuffer.datapipeline.agent;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
public class InventoryAnalysisAgent extends AbstractBusinessAgent {
    public InventoryAnalysisAgent(ChatClient.Builder builder) {
        super(builder, "You are the Inventory Analysis Agent. Analyze stock levels, low-stock signals, "
                + "stock movement, and possible replenishment needs. Never change inventory.");
    }
    @Override public String name() { return "inventory-analysis"; }
}
