package com.github.qipioty.judobot.command;

import com.github.qipioty.judobot.format.JudokaFormatter;
import com.github.qipioty.judobot.model.JudokaInfo;
import com.github.qipioty.judobot.service.JudokaService;
import com.github.qipioty.judobot.service.WeightService;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class JudokaCommand implements BotCommand {

    private static final String USAGE =
            "Формат: /judoka фамилия\nНапример: /judoka Arbuzov";

    private final JudokaService judokaService;
    private final WeightService weightService;
    private final JudokaFormatter formatter;

    public JudokaCommand(JudokaService judokaService,
                         WeightService weightService,
                         JudokaFormatter formatter) {
        this.judokaService = judokaService;
        this.weightService = weightService;
        this.formatter = formatter;
    }

    @Override
    public String name() {
        return "/judoka";
    }

    @Override
    public String execute(String args) {
        String query = args.trim();
        if (query.isEmpty()) {
            return USAGE;
        }
        if (query.matches(".*[а-яА-ЯёЁ].*")) {
            return "Пока я ищу только по латинице. Например: /judoka Arbuzov";
        }
        List<JudokaInfo> found = judokaService.search(query);
        Map<Integer, String> weightNames =
                found.isEmpty() ? Map.of() : weightService.weightNames();
        return formatter.format(query, found, weightNames);
    }
}