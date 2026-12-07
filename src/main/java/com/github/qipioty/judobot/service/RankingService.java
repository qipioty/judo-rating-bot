package com.github.qipioty.judobot.service;

import com.github.qipioty.judobot.ijf.IjfApiClient;
import com.github.qipioty.judobot.ijf.RankingParser;
import com.github.qipioty.judobot.model.Gender;
import com.github.qipioty.judobot.model.RankingPage;
import com.github.qipioty.judobot.model.WeightCategory;
import org.springframework.stereotype.Service;

@Service
public class RankingService {

    private static final int PER_PAGE = 10;

    private final IjfApiClient client;
    private final RankingParser parser;

    public RankingService(IjfApiClient client, RankingParser parser) {
        this.client = client;
        this.parser = parser;
    }

    public RankingPage getRanking(Gender gender, WeightCategory weight, int page) {
        String genderParam = gender == Gender.MALE ? "m" : "f";
        String json = client.get("/Rankings?Type=wrl&Age=sen&Gender=" + genderParam
                + "&IdWeight=" + weight.id()
                + "&PerPage=" + PER_PAGE
                + "&Page=" + page);
        return parser.parse(json);
    }
}