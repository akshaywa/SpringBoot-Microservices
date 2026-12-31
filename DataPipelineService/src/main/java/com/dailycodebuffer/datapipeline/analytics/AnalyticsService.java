package com.dailycodebuffer.datapipeline.analytics;
import com.dailycodebuffer.datapipeline.entity.PipelineEvent;
import com.dailycodebuffer.datapipeline.repository.PipelineEventRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
@Service
public class AnalyticsService{
 private final PipelineEventRepository repository;private final ObjectMapper mapper;
 public AnalyticsService(PipelineEventRepository repository,ObjectMapper mapper){this.repository=repository;this.mapper=mapper;}
 public AnalyticsSnapshot snapshot(){
  List<PipelineEvent> events=repository.findAllByOrderByReceivedAtDesc();
  Map<String,Long> orders=new TreeMap<>(),payments=new TreeMap<>(),stock=new TreeMap<>();
  BigDecimal amount=BigDecimal.ZERO;long orderCount=0,paymentCount=0,inventoryCount=0,delta=0;
  for(PipelineEvent event:events){
   JsonNode p;try{p=mapper.readTree(event.getPayload()==null?"{}":event.getPayload());}catch(Exception ex){p=mapper.createObjectNode();}
   String status=first(p,"status","paymentStatus","orderStatus");
   if("ORDER".equals(event.getDomain())){orderCount++;orders.merge(status==null?event.getEventType():status,1L,Long::sum);}
   else if("PAYMENT".equals(event.getDomain())){paymentCount++;payments.merge(status==null?event.getEventType():status,1L,Long::sum);amount=amount.add(decimal(p,"amount","paymentAmount","totalAmount"));}
   else if("INVENTORY".equals(event.getDomain())){
    inventoryCount++;delta+=number(p,"quantityDelta","delta","quantity");
    String sku=first(p,"sku","productId");Long current=nullableLong(p,"availableQuantity","stockQuantity","currentStock");
    if(sku!=null&&current!=null)stock.putIfAbsent(sku,current);
   }
  }
  return new AnalyticsSnapshot(Instant.now(),events.size(),orderCount,paymentCount,inventoryCount,orders,payments,amount,delta,stock);
 }
 private String first(JsonNode p,String...keys){for(String k:keys)if(p.hasNonNull(k))return p.get(k).asText();return null;}
 private BigDecimal decimal(JsonNode p,String...keys){for(String k:keys)if(p.hasNonNull(k))try{return p.get(k).decimalValue();}catch(Exception ignored){return BigDecimal.ZERO;}return BigDecimal.ZERO;}
 private long number(JsonNode p,String...keys){Long n=nullableLong(p,keys);return n==null?0:n;}
 private Long nullableLong(JsonNode p,String...keys){for(String k:keys)if(p.hasNonNull(k)&&p.get(k).canConvertToLong())return p.get(k).asLong();return null;}
}