package com.github.qipioty.judobot.ijf;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.qipioty.judobot.model.RankingEntry;
import com.github.qipioty.judobot.model.RankingPage;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class RankingParser {

    private final ObjectMapper mapper = new ObjectMapper();

    public RankingPage parse(String json) {
        try {
            JsonNode ranking = mapper.readTree(json).path("ranking");
            List<RankingEntry> entries = new ArrayList<>();
            for (JsonNode item : ranking.path("list")) {
                JsonNode judoka = item.path("judoka");
                int place = item.path("place").asInt();
                entries.add(new RankingEntry(
                        place,
                        item.path("previousPlace").asInt(place),
                        judoka.path("givenName").asText(),
                        judoka.path("familyName").asText(),
                        judoka.path("nationality").path("short").asText(),
                        item.path("totalPoints").asInt()));
            }
            return new RankingPage(entries,
                    ranking.path("hasMore").asBoolean(),
                    ranking.path("page").asInt(1));
        } catch (JsonProcessingException e) {
            throw new IjfApiException("Не удалось разобрать рейтинг IJF", e);
        }
    }
}