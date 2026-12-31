package com.dailycodebuffer.datapipeline.agent;
import com.dailycodebuffer.datapipeline.ai.AgentModel;
import org.springframework.stereotype.Component;
@Component public class OrderAnalysisAgent extends AbstractBusinessAgent{
 public OrderAnalysisAgent(AgentModel model){super(model,"Order Analysis Agent: analyze order volumes, status distribution and cancellations.");}
 public String name(){return "order-analysis";}
}