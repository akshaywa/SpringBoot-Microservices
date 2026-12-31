package com.dailycodebuffer.datapipeline.agent;

import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class AgentOrchestrator {

    private final Map<AgentType, BusinessAgent> agents;

    public AgentOrchestrator(OrderAnalysisAgent order,
                             PaymentAnalysisAgent payment,
                             InventoryAnalysisAgent inventory,
                             SalesAnalyticsAgent sales,
                             RecommendationAgent recommendation) {
        Map<AgentType, BusinessAgent> registry = new EnumMap<>(AgentType.class);
        registry.put(AgentType.ORDER_ANALYSIS, order);
        registry.put(AgentType.PAYMENT_ANALYSIS, payment);
        registry.put(AgentType.INVENTORY_ANALYSIS, inventory);
        registry.put(AgentType.SALES_ANALYTICS, sales);
        registry.put(AgentType.RECOMMENDATION, recommendation);
        this.agents = Map.copyOf(registry);
    }

    public AgentResult execute(AgentType type, String context) {
        if (type == AgentType.BUSINESS_OVERVIEW) {
            List<AgentResult> findings = List.of(
                    execute(AgentType.ORDER_ANALYSIS, context),
                    execute(AgentType.PAYMENT_ANALYSIS, context),
                    execute(AgentType.INVENTORY_ANALYSIS, context),
                    execute(AgentType.SALES_ANALYTICS, context));
            String combined = findings.stream()
                    .map(result -> result.agent() + ":\n" + result.output())
                    .reduce((left, right) -> left + "\n\n" + right)
                    .orElse("No findings available.");
            AgentResult recommendations = execute(AgentType.RECOMMENDATION, combined);
            return new AgentResult("business-overview", recommendations.output());
        }

        BusinessAgent agent = agents.get(type);
        if (agent == null) {
            throw new IllegalArgumentException("Unsupported agent type: " + type);
        }
        return new AgentResult(agent.name(), agent.analyze(context));
    }

    public record AgentResult(String agent, String output) {}
}
