package com.github.qipioty.judobot.model;

import java.util.List;

public record RankingPage(List<RankingEntry> entries, boolean hasMore, int page) {
}