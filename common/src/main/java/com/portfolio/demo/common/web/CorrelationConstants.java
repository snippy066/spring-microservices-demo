package com.portfolio.demo.common.web;

/**
 * Constants used to propagate a correlation id across services (HTTP + messaging).
 * The API gateway generates the id if absent; downstream services echo it and
 * include it in logs and Kafka message headers so a single request can be traced
 * end-to-end alongside Micrometer/Brave trace ids.
 */
public final class CorrelationConstants {

    private CorrelationConstants() {
    }

    /** HTTP header carrying the correlation id. */
    public static final String CORRELATION_ID_HEADER = "X-Correlation-Id";

    /** Kafka record header carrying the correlation id. */
    public static final String CORRELATION_ID_KAFKA_HEADER = "correlation-id";

    /** MDC key used for logging the correlation id. */
    public static final String CORRELATION_ID_MDC_KEY = "correlationId";
}
