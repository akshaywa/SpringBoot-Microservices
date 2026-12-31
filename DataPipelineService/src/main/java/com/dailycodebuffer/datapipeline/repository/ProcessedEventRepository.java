package com.dailycodebuffer.datapipeline.repository;

import com.dailycodebuffer.datapipeline.entity.ProcessedEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProcessedEventRepository extends JpaRepository<ProcessedEvent, Long> {

    boolean existsByEventId(String eventId);

    List<ProcessedEvent> findTop50ByOrderByReceivedAtDesc();
}
