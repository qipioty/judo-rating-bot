package com.github.qipioty.judobot.service;

import com.github.qipioty.judobot.ijf.IjfApiClient;
import com.github.qipioty.judobot.ijf.WeightCategoryParser;
import com.github.qipioty.judobot.model.Gender;
import com.github.qipioty.judobot.model.WeightCategory;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class WeightService {

    private static final String AGE_SENIORS = "sen";

    private final IjfApiClient client;
    private final WeightCategoryParser parser;

    public WeightService(IjfApiClient client, WeightCategoryParser parser) {
        this.client = client;
        this.parser = parser;
    }

    public List<WeightCategory> getWeights(Gender gender) {
        String json = client.get("/Rankings/Categories?Type=wrl");
        return parser.parse(json, AGE_SENIORS, gender);
    }

    public Map<Integer, String> weightNames() {
        String json = client.get("/Rankings/Categories?Type=wrl");
        return parser.parseAllNames(json);
    }
}