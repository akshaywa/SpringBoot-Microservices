package com.dailycodebuffer.datapipeline.messaging;
import com.dailycodebuffer.datapipeline.service.PipelineEventProcessor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
@Component public class InventoryEventListener{
 private final PipelineEventProcessor processor;
 public InventoryEventListener(PipelineEventProcessor processor){this.processor=processor;}
 @KafkaListener(topics="${app.kafka.topics.inventory-events}",groupId="${spring.kafka.consumer.group-id}",autoStartup="${app.kafka.listener.enabled:true}")
 public void consume(String message){processor.process("INVENTORY",message);}
}