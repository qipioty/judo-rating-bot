package com.github.qipioty.judobot.ijf;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.qipioty.judobot.model.Gender;
import com.github.qipioty.judobot.model.WeightCategory;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class WeightCategoryParser {

    private final ObjectMapper mapper = new ObjectMapper();

    public List<WeightCategory> parse(String json, String ageShort, Gender gender) {
        String field = gender == Gender.MALE ? "maleCodeAge" : "femaleCodeAge";
        try {
            JsonNode root = mapper.readTree(json);
            for (JsonNode ranking : root) {
                if (!"wrl".equals(ranking.path("type").asText())) {
                    continue;
                }
                for (JsonNode age : ranking.path("ages")) {
                    if (!ageShort.equals(age.path("short").asText())) {
                        continue;
                    }
                    List<WeightCategory> result = new ArrayList<>();
                    for (JsonNode weight : age.path(field).path("codeWeights")) {
                        result.add(new WeightCategory(
                                weight.path("idWeight").asInt(),
                                weight.path("name").asText(),
                                weight.path("fullName").asText()));
                    }
                    if (!result.isEmpty()) {
                        return result;
                    }
                }
            }
        } catch (JsonProcessingException e) {
            throw new IjfApiException("Не удалось разобрать ответ IJF", e);
        }
        throw new IjfApiException("В ответе IJF нет весовых категорий");
    }

    public Map<Integer, String> parseAllNames(String json) {
        try {
            Map<Integer, String> names = new HashMap<>();
            for (JsonNode ranking : mapper.readTree(json)) {
                if (!"wrl".equals(ranking.path("type").asText())) {
                    continue;
                }
                for (JsonNode age : ranking.path("ages")) {
                    String suffix = "sen".equals(age.path("short").asText())
                            ? "" : " (" + age.path("name").asText() + ")";
                    for (String field : List.of("maleCodeAge", "femaleCodeAge")) {
                        for (JsonNode weight : age.path(field).path("codeWeights")) {
                            names.put(weight.path("idWeight").asInt(),
                                    weight.path("fullName").asText() + suffix);
                        }
                    }
                }
            }
            return names;
        } catch (JsonProcessingException e) {
            throw new IjfApiException("Не удалось разобрать ответ IJF", e);
        }
    }
}