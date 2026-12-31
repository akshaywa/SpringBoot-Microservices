package com.dailycodebuffer.datapipeline.config;
import com.dailycodebuffer.datapipeline.service.PipelineEventProcessor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.time.Instant;
@Component @Profile("mock")
public class MockDataLoader implements CommandLineRunner{
 private final PipelineEventProcessor processor;
 public MockDataLoader(PipelineEventProcessor processor){this.processor=processor;}
 public void run(String...args){
  String now=Instant.now().toString();
  processor.process("ORDER","{\"eventId\":\"demo-order-1\",\"eventType\":\"ORDER_CREATED\",\"orderId\":\"ORD-1\",\"eventTime\":\""+now+"\",\"payload\":{\"status\":\"CREATED\",\"totalAmount\":1299}}");
  processor.process("ORDER","{\"eventId\":\"demo-order-2\",\"eventType\":\"ORDER_CANCELLED\",\"orderId\":\"ORD-2\",\"eventTime\":\""+now+"\",\"payload\":{\"status\":\"CANCELLED\",\"totalAmount\":899}}");
  processor.process("PAYMENT","{\"eventId\":\"demo-payment-1\",\"eventType\":\"PAYMENT_SUCCESS\",\"paymentId\":\"PAY-1\",\"eventTime\":\""+now+"\",\"payload\":{\"status\":\"SUCCESS\",\"amount\":1299}}");
  processor.process("PAYMENT","{\"eventId\":\"demo-payment-2\",\"eventType\":\"PAYMENT_FAILED\",\"paymentId\":\"PAY-2\",\"eventTime\":\""+now+"\",\"payload\":{\"status\":\"FAILED\",\"amount\":899}}");
  processor.process("INVENTORY","{\"eventId\":\"demo-stock-1\",\"eventType\":\"STOCK_UPDATED\",\"sku\":\"SKU-RED\",\"eventTime\":\""+now+"\",\"payload\":{\"sku\":\"SKU-RED\",\"availableQuantity\":4,\"quantityDelta\":-2}}");
  processor.process("INVENTORY","{\"eventId\":\"demo-stock-2\",\"eventType\":\"STOCK_UPDATED\",\"sku\":\"SKU-BLUE\",\"eventTime\":\""+now+"\",\"payload\":{\"sku\":\"SKU-BLUE\",\"availableQuantity\":35,\"quantityDelta\":5}}");
 }
}