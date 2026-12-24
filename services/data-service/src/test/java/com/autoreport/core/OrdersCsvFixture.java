package com.autoreport.core;

import com.autoreport.core.ingestion.OrderCsvParser;
import com.autoreport.core.ingestion.ParsedOrder;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class OrdersCsvFixture {

    private OrdersCsvFixture() {
    }

    public static List<String> lines() {
        try (InputStream in = OrdersCsvFixture.class.getResourceAsStream("/orders.csv")) {
            if (in == null) {
                throw new IllegalStateException("orders.csv not found in src/test/resources");
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).lines().toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static List<ParsedOrder> accepted() {
        return new OrderCsvParser().parse(lines()).accepted();
    }
}
