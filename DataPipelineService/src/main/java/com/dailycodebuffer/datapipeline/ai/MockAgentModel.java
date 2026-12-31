package com.dailycodebuffer.datapipeline.ai;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
@Component @Profile("mock")
public class MockAgentModel implements AgentModel{
 public String generate(String instructions,String context){return "MOCK AI (no external model call)\nAgent: "+instructions+"\nPostgreSQL analytics snapshot: "+context+"\nRecommendation: review the metrics above and validate anomalies before taking business action.";}
}