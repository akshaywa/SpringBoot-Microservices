package com.dailycodebuffer.datapipeline.agent;
import com.dailycodebuffer.datapipeline.ai.AgentModel;
abstract class AbstractBusinessAgent implements BusinessAgent{
 private final AgentModel model;private final String instructions;
 AbstractBusinessAgent(AgentModel model,String instructions){this.model=model;this.instructions=instructions;}
 public String analyze(String context){return model.generate(instructions,context);}
}