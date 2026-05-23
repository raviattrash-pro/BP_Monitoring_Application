package com.bpdashboard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BpDashboardApplication {
    public static void main(String[] args) {
        normalizeDatasourceUrl();
        SpringApplication.run(BpDashboardApplication.class, args);
    }

    private static void normalizeDatasourceUrl() {
        String configuredUrl = firstNonBlank(
                System.getenv("SPRING_DATASOURCE_URL"),
                System.getenv("DB_URL"),
                System.getProperty("spring.datasource.url"));

        if (configuredUrl == null) {
            return;
        }

        String normalizedUrl = configuredUrl.trim();

        int duplicateStart = normalizedUrl.indexOf('(');
        if (duplicateStart >= 0) {
            normalizedUrl = normalizedUrl.substring(0, duplicateStart).trim();
        }

        normalizedUrl = normalizedUrl.replace("jdbc:mysql:///[", "jdbc:mysql://");
        normalizedUrl = normalizedUrl.replace("jdbc:mysql://[", "jdbc:mysql://");

        int schemeIndex = normalizedUrl.indexOf("jdbc:mysql://");
        int queryIndex = normalizedUrl.indexOf('?', schemeIndex >= 0 ? schemeIndex : 0);
        int authorityEnd = queryIndex >= 0 ? queryIndex : normalizedUrl.length();
        String authority = normalizedUrl.substring("jdbc:mysql://".length(), authorityEnd);
        if (authority.endsWith("]")) {
            normalizedUrl = normalizedUrl.substring(0, authorityEnd - 1) + normalizedUrl.substring(authorityEnd);
        }

        if (!configuredUrl.equals(normalizedUrl)) {
            System.setProperty("spring.datasource.url", normalizedUrl);
            System.out.println("Normalized datasource URL for startup.");
        }
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }
}
