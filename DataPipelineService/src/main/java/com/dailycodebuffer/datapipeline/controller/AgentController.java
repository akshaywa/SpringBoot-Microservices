package com.dailycodebuffer.datapipeline.controller;

import com.dailycodebuffer.datapipeline.agent.AgentOrchestrator;
import com.dailycodebuffer.datapipeline.agent.AgentType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/v1/agents")
public class AgentController {

    private final AgentOrchestrator orchestrator;

    public AgentController(AgentOrchestrator orchestrator) {
        this.orchestrator = orchestrator;
    }

    @PostMapping("/execute")
    public AgentResponse execute(@Valid @RequestBody AgentRequest request) {
        AgentOrchestrator.AgentResult result =
                orchestrator.execute(request.agentType(), request.context());
        return new AgentResponse(result.agent(), result.output(), Instant.now());
    }

    public record AgentRequest(@NotNull AgentType agentType, @NotBlank String context) {}
    public record AgentResponse(String agent, String output, Instant completedAt) {}
}
