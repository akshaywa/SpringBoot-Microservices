package com.dailycodebuffer.datapipeline.agent;
import com.dailycodebuffer.datapipeline.ai.AgentModel;
import org.springframework.stereotype.Component;
@Component public class RecommendationAgent extends AbstractBusinessAgent{
 public RecommendationAgent(AgentModel model){super(model,"Recommendation Agent: prioritize measurable business recommendations from supplied findings.");}
 public String name(){return "recommendation";}
}