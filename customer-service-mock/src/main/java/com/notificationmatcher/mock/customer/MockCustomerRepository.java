package com.notificationmatcher.mock.customer;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class MockCustomerRepository {

    private final Map<String, Map<String, Object>> customers;

    public MockCustomerRepository() {
        List<Map<String, Object>> list = List.of(
                customer("C001", "Alice Johnson",  "US", 34, "premium",  true,  "en"),
                customer("C002", "Bob Smith",       "US", 22, "standard", false, "en"),
                customer("C003", "Carlos Rivera",   "MX", 45, "premium",  true,  "es"),
                customer("C004", "Diana Park",      "KR", 28, "standard", false, "ko"),
                customer("C005", "Eve Müller",      "DE", 31, "premium",  true,  "de"),
                customer("C006", "Frank Nguyen",    "US", 19, "trial",    false, "en"),
                customer("C007", "Grace Kim",       "KR", 52, "premium",  true,  "ko"),
                customer("C008", "Hiro Tanaka",     "JP", 37, "standard", true,  "ja"),
                customer("C009", "Isla Brown",      "GB", 26, "trial",    false, "en"),
                customer("C010", "Jack Wilson",     "AU", 41, "premium",  true,  "en")
        );

        customers = list.stream()
                .collect(Collectors.toMap(c -> (String) c.get("id"), Function.identity()));
    }

    public Optional<Map<String, Object>> findById(String id) {
        return Optional.ofNullable(customers.get(id));
    }

    public Map<String, Map<String, Object>> findAll() {
        return customers;
    }

    private static Map<String, Object> customer(String id, String name, String country,
                                                 int age, String segment,
                                                 boolean emailVerified, String language) {
        return Map.of(
                "id",            id,
                "name",          name,
                "country",       country,
                "age",           age,
                "segment",       segment,
                "emailVerified", emailVerified,
                "language",      language
        );
    }
}
