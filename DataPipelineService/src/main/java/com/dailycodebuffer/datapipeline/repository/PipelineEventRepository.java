package com.dailycodebuffer.datapipeline.repository;
import com.dailycodebuffer.datapipeline.entity.PipelineEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface PipelineEventRepository extends JpaRepository<PipelineEvent,Long>{
 boolean existsByEventId(String eventId);
 List<PipelineEvent> findAllByOrderByReceivedAtDesc();
 List<PipelineEvent> findTop100ByOrderByReceivedAtDesc();
}