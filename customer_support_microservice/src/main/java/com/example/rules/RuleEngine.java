package com.example.customer_support_microservice.rules;

import org.springframework.stereotype.Component;
import java.util.*;

@Component
public class RuleEngine {

    private record Rule(String keyword, String reply) {}

    private final List<Rule> rules = List.of(
            new Rule("password", "If you forgot your password, an admin can reset it."),
            new Rule("login", "Check your credentials or ask an admin to help."),
            new Rule("device", "You can view or assign devices from the Devices page."),
            new Rule("assign", "Admins assign devices in the Assign menu."),
            new Rule("consumption", "Consumption updates every 10 seconds."),
            new Rule("limit", "Each device has a maximum consumption."),
            new Rule("alert", "Overconsumption alerts appear in real time."),
            new Rule("chart", "Charts show hourly aggregated energy."),
            new Rule("profile", "You can edit your profile in the Profile section."),
            new Rule("help", "How can I assist you today?"),
            new Rule("error", "If an error occurs, try refreshing or ask an admin.")
    );

    public Optional<String> answer(String text) {
        String lower = text.toLowerCase(Locale.ROOT);
        return rules.stream()
                .filter(r -> lower.contains(r.keyword()))
                .map(Rule::reply)
                .findFirst();
    }
}
