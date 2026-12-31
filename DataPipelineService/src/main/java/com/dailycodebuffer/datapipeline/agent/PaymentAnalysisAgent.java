package com.dailycodebuffer.datapipeline.agent;
import com.dailycodebuffer.datapipeline.ai.AgentModel;
import org.springframework.stereotype.Component;
@Component public class PaymentAnalysisAgent extends AbstractBusinessAgent{
 public PaymentAnalysisAgent(AgentModel model){super(model,"Payment Analysis Agent: analyze payment status, amount and failures. Never initiate payments or refunds.");}
 public String name(){return "payment-analysis";}
}