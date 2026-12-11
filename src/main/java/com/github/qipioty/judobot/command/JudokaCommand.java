package com.github.qipioty.judobot.command;

import com.github.qipioty.judobot.format.JudokaFormatter;
import com.github.qipioty.judobot.model.JudokaInfo;
import com.github.qipioty.judobot.service.JudokaService;
import com.github.qipioty.judobot.service.Transliterator;
import com.github.qipioty.judobot.service.WeightService;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class JudokaCommand implements BotCommand {

    private static final String USAGE =
            "Формат: /judoka фамилия\nНапример: /judoka Arbuzov или /judoka Арбузов";

    private final JudokaService judokaService;
    private final WeightService weightService;
    private final JudokaFormatter formatter;
    private final Transliterator transliterator;

    public JudokaCommand(JudokaService judokaService,
                         WeightService weightService,
                         JudokaFormatter formatter,
                         Transliterator transliterator) {
        this.judokaService = judokaService;
        this.weightService = weightService;
        this.formatter = formatter;
        this.transliterator = transliterator;
    }

    @Override
    public String name() {
        return "/judoka";
    }

    @Override
    public Reply reply(String args) {
        String query = args.trim();
        if (query.isEmpty()) {
            return Reply.text(USAGE);
        }
        List<JudokaInfo> found = search(query);
        Map<Integer, String> weightNames =
                found.isEmpty() ? Map.of() : weightService.weightNames();
        return Reply.text(formatter.format(query, found, weightNames));
    }

    private List<JudokaInfo> search(String query) {
        if (!transliterator.hasCyrillic(query)) {
            return judokaService.search(query);
        }
        for (String candidate : transliterator.candidates(query)) {
            List<JudokaInfo> found = judokaService.search(candidate);
            if (!found.isEmpty()) {
                return found;
            }
        }
        return List.of();
    }
}