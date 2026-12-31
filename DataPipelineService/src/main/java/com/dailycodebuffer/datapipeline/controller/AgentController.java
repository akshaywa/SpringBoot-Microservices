package com.dailycodebuffer.datapipeline.controller;
import com.dailycodebuffer.datapipeline.agent.AgentOrchestrator;
import com.dailycodebuffer.datapipeline.agent.AgentType;
import com.dailycodebuffer.datapipeline.analytics.AnalyticsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
@RestController @RequestMapping("/api/v1/agents")
public class AgentController{
 private final AgentOrchestrator orchestrator;private final AnalyticsService analytics;private final ObjectMapper mapper;
 public AgentController(AgentOrchestrator orchestrator,AnalyticsService analytics,ObjectMapper mapper){this.orchestrator=orchestrator;this.analytics=analytics;this.mapper=mapper;}
 @PostMapping("/execute") public AgentResponse execute(@Valid @RequestBody AgentRequest request)throws Exception{
  String context=mapper.writeValueAsString(analytics.snapshot());
  if(request.question()!=null&&!request.question().isBlank())context+="\nBusiness question: "+request.question();
  AgentOrchestrator.AgentResult result=orchestrator.execute(request.agentType(),context);
  return new AgentResponse(result.agent(),result.output(),Instant.now());
 }
 public record AgentRequest(@NotNull AgentType agentType,String question){}
 public record AgentResponse(String agent,String output,Instant completedAt){}
}