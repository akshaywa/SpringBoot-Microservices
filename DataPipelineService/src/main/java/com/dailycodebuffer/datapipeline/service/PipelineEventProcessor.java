package com.dailycodebuffer.datapipeline.service;
import com.dailycodebuffer.datapipeline.entity.PipelineEvent;
import com.dailycodebuffer.datapipeline.repository.PipelineEventRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
@Service
public class PipelineEventProcessor {
 private final ObjectMapper mapper; private final PipelineEventRepository repository;
 public PipelineEventProcessor(ObjectMapper mapper,PipelineEventRepository repository){this.mapper=mapper;this.repository=repository;}
 @Transactional public void process(String domain,String raw){
  try{
   JsonNode root=mapper.readTree(raw); String id=text(root,"eventId"),type=text(root,"eventType");
   if(id==null||type==null)throw new IllegalArgumentException("eventId and eventType are required");
   if(repository.existsByEventId(id))return;
   JsonNode payload=root.path("payload").isMissingNode()?mapper.createObjectNode():root.path("payload");
   String key=first(root,payload,"orderId","paymentId","productId","sku");
   String time=text(root,"eventTime"); Instant at=time==null?null:Instant.parse(time);
   repository.save(new PipelineEvent(id,domain,type,key,at,mapper.writeValueAsString(payload),Instant.now()));
  }catch(IllegalArgumentException e){throw e;}catch(Exception e){throw new IllegalArgumentException("Invalid "+domain+" event",e);}
 }
 private String first(JsonNode a,JsonNode b,String...fields){for(String f:fields){String v=text(a,f);if(v==null)v=text(b,f);if(v!=null)return v;}return null;}
 private String text(JsonNode n,String f){JsonNode v=n==null?null:n.get(f);return v==null||v.isNull()||v.asText().isBlank()?null:v.asText();}
}