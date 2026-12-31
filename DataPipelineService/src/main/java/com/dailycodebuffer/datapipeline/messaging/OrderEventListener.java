package com.dailycodebuffer.datapipeline.messaging;
import com.dailycodebuffer.datapipeline.service.PipelineEventProcessor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
@Component public class OrderEventListener{
 private final PipelineEventProcessor processor;
 public OrderEventListener(PipelineEventProcessor processor){this.processor=processor;}
 @KafkaListener(topics="${app.kafka.topics.order-events}",groupId="${spring.kafka.consumer.group-id}",autoStartup="${app.kafka.listener.enabled:true}")
 public void consume(String message){processor.process("ORDER",message);}
}