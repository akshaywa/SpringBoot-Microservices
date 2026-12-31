package com.dailycodebuffer.datapipeline.controller;

import com.dailycodebuffer.datapipeline.entity.ProcessedEvent;
import com.dailycodebuffer.datapipeline.repository.ProcessedEventRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/pipeline")
public class PipelineController {

    private final ProcessedEventRepository repository;

    public PipelineController(ProcessedEventRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/summary")
    public Map<String, Object> summary() {
        return Map.of(
                "processedEventCount", repository.count(),
                "recentEvents", repository.findTop50ByOrderByReceivedAtDesc()
        );
    }

    @GetMapping("/events")
    public List<ProcessedEvent> recentEvents() {
        return repository.findTop50ByOrderByReceivedAtDesc();
    }
}
