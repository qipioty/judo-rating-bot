package com.github.qipioty.judobot.ijf;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.qipioty.judobot.model.Gender;
import com.github.qipioty.judobot.model.JudokaInfo;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class JudokaParser {

    private final ObjectMapper mapper = new ObjectMapper();

    public List<JudokaInfo> parse(String json) {
        try {
            List<JudokaInfo> result = new ArrayList<>();
            for (JsonNode item : mapper.readTree(json).path("judoka")) {
                result.add(new JudokaInfo(
                        item.path("idJudoka").asInt(),
                        item.path("firstName").asText(),
                        item.path("lastName").asText(),
                        "f".equals(item.path("gender").asText()) ? Gender.FEMALE : Gender.MALE,
                        item.path("nationality").path("short").asText(),
                        intOrNull(item, "idWeightCategory"),
                        intOrNull(item, "rank"),
                        intOrNull(item, "points")));
            }
            return result;
        } catch (JsonProcessingException e) {
            throw new IjfApiException("Не удалось разобрать результаты поиска IJF", e);
        }
    }

    private Integer intOrNull(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return (value == null || value.isNull()) ? null : value.asInt();
    }
}