package helpers;

import com.fasterxml.jackson.databind.JsonNode;

public class ReverseGeocodeHelper {
    public String getTextOrNull(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return (value != null && !value.isNull()) ? value.asText() : null;
    }
}
