package com.dailycodebuffer.datapipeline.controller;
import com.dailycodebuffer.datapipeline.analytics.AnalyticsService;
import com.dailycodebuffer.datapipeline.analytics.AnalyticsSnapshot;
import com.dailycodebuffer.datapipeline.repository.PipelineEventRepository;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController @RequestMapping("/api/v1/analytics")
public class AnalyticsController{
 private final AnalyticsService analytics;private final PipelineEventRepository repository;
 public AnalyticsController(AnalyticsService analytics,PipelineEventRepository repository){this.analytics=analytics;this.repository=repository;}
 @GetMapping("/summary") public AnalyticsSnapshot summary(){return analytics.snapshot();}
 @GetMapping("/events") public Map<String,Object> events(){return Map.of("count",repository.count(),"events",repository.findTop100ByOrderByReceivedAtDesc());}
}