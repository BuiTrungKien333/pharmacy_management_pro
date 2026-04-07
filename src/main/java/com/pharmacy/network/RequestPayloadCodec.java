package com.pharmacy.network;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Normalizes the {@code payload} JSON field to a {@link String} for business handlers:
 * <ul>
 *   <li>{@code null} / missing → {@code null}</li>
 *   <li>JSON object or array → compact JSON text via {@link ObjectMapper#writeValueAsString(Object)}</li>
 *   <li>JSON string → unquoted text (value only)</li>
 *   <li>number / boolean / other value nodes → stable text form</li>
 * </ul>
 * Avoids {@link JsonNode#toString()} ambiguity (e.g. quoted strings vs raw text).
 */
public final class RequestPayloadCodec {

    private RequestPayloadCodec() {
    }

    public static String toPayloadString(JsonNode payloadNode, ObjectMapper mapper) throws Exception {
        if (payloadNode == null || payloadNode.isNull()) {
            return null;
        }
        if (payloadNode.isObject() || payloadNode.isArray()) {
            return mapper.writeValueAsString(payloadNode);
        }
        if (payloadNode.isTextual()) {
            return payloadNode.asString();
        }
        if (payloadNode.isNumber() || payloadNode.isBoolean()) {
            return payloadNode.asString();
        }
        return mapper.writeValueAsString(payloadNode);
    }
}
