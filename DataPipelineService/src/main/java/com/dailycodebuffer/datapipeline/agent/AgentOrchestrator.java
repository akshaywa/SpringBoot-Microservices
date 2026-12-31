package com.dailycodebuffer.datapipeline.agent;
import org.springframework.stereotype.Service;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
@Service public class AgentOrchestrator{
 private final Map<AgentType,BusinessAgent> agents;
 public AgentOrchestrator(OrderAnalysisAgent order,PaymentAnalysisAgent payment,InventoryAnalysisAgent inventory,SalesAnalyticsAgent sales,RecommendationAgent recommendation){
  Map<AgentType,BusinessAgent> map=new EnumMap<>(AgentType.class);map.put(AgentType.ORDER_ANALYSIS,order);map.put(AgentType.PAYMENT_ANALYSIS,payment);map.put(AgentType.INVENTORY_ANALYSIS,inventory);map.put(AgentType.SALES_ANALYTICS,sales);map.put(AgentType.RECOMMENDATION,recommendation);agents=Map.copyOf(map);
 }
 public AgentResult execute(AgentType type,String context){
  if(type==AgentType.BUSINESS_OVERVIEW){
   List<AgentResult> results=List.of(execute(AgentType.ORDER_ANALYSIS,context),execute(AgentType.PAYMENT_ANALYSIS,context),execute(AgentType.INVENTORY_ANALYSIS,context),execute(AgentType.SALES_ANALYTICS,context));
   String combined=results.stream().map(r->r.agent()+":\n"+r.output()).reduce((a,b)->a+"\n\n"+b).orElse("No findings");
   return new AgentResult("business-overview",agents.get(AgentType.RECOMMENDATION).analyze(combined));
  }
  BusinessAgent agent=agents.get(type);if(agent==null)throw new IllegalArgumentException("Unsupported agent: "+type);
  return new AgentResult(agent.name(),agent.analyze(context));
 }
 public record AgentResult(String agent,String output){}
}