package com.dailycodebuffer.datapipeline.analytics;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
public record AnalyticsSnapshot(Instant generatedAt,long totalEvents,long orderEvents,long paymentEvents,long inventoryEvents,Map<String,Long> orderStatuses,Map<String,Long> paymentStatuses,BigDecimal paymentAmountTotal,long inventoryQuantityDelta,Map<String,Long> latestStockBySku){}