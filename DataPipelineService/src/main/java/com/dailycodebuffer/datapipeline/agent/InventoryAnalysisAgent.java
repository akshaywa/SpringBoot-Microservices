package com.dailycodebuffer.datapipeline.agent;
import com.dailycodebuffer.datapipeline.ai.AgentModel;
import org.springframework.stereotype.Component;
@Component public class InventoryAnalysisAgent extends AbstractBusinessAgent{
 public InventoryAnalysisAgent(AgentModel model){super(model,"Inventory Analysis Agent: analyze stock signals and inventory movement. Never change inventory.");}
 public String name(){return "inventory-analysis";}
}