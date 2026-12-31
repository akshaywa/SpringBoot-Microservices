package com.dailycodebuffer.datapipeline.agent;
import com.dailycodebuffer.datapipeline.ai.AgentModel;
import org.springframework.stereotype.Component;
@Component public class SalesAnalyticsAgent extends AbstractBusinessAgent{
 public SalesAnalyticsAgent(AgentModel model){super(model,"Sales Analytics Agent: analyze orders, payment amounts and sales trends; state data limitations.");}
 public String name(){return "sales-analytics";}
}