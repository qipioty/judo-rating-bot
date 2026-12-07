package com.github.qipioty.judobot.command;

import java.util.List;

public record Reply(String text, List<List<Button>> buttons) {

    public record Button(String label, String data) {
    }

    public static Reply text(String text) {
        return new Reply(text, List.of());
    }

    public boolean hasButtons() {
        return !buttons.isEmpty();
    }
}