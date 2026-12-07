package com.github.qipioty.judobot.service;

import com.github.qipioty.judobot.ijf.IjfApiClient;
import com.github.qipioty.judobot.ijf.JudokaParser;
import com.github.qipioty.judobot.model.JudokaInfo;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class JudokaService {

    private final IjfApiClient client;
    private final JudokaParser parser;

    public JudokaService(IjfApiClient client, JudokaParser parser) {
        this.client = client;
        this.parser = parser;
    }

    public List<JudokaInfo> search(String query) {
        String encoded = URLEncoder.encode(query, StandardCharsets.UTF_8);
        String json = client.get("/Search/GlobalSearch?Query=" + encoded
                + "&Group=judoka&Page=1&PerPage=12");
        return parser.parse(json);
    }
}