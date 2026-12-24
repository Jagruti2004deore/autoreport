package com.autoreport.core.analytics;

import com.autoreport.core.ingestion.OrderStatus;
import com.autoreport.core.ingestion.ParsedOrder;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public final class SalesCalculator {

    private SalesCalculator() {
    }

    public static BigDecimal totalFor(List<ParsedOrder> orders, OrderStatus status) {
        return orders.stream()
                .filter(o -> o.status() == status)
                .map(ParsedOrder::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public static long countFor(List<ParsedOrder> orders, OrderStatus status) {
        return orders.stream()
                .filter(o -> o.status() == status)
                .count();
    }

    // Net revenue = PAID minus REFUNDED.
    public static BigDecimal netRevenue(List<ParsedOrder> orders) {
        return totalFor(orders, OrderStatus.PAID).subtract(totalFor(orders, OrderStatus.REFUNDED));
    }

    // PAID revenue per day, sorted by date.
    public static Map<LocalDate, BigDecimal> paidRevenuePerDay(List<ParsedOrder> orders) {
        return orders.stream()
                .filter(o -> o.status() == OrderStatus.PAID)
                .collect(Collectors.groupingBy(
                        ParsedOrder::orderDate,
                        TreeMap::new,
                        Collectors.reducing(BigDecimal.ZERO, ParsedOrder::amount, BigDecimal::add)));
    }

    // PAID revenue per product, highest first (ties broken by product name).
    public static Map<String, BigDecimal> paidRevenuePerProduct(List<ParsedOrder> orders) {
        Map<String, BigDecimal> totals = orders.stream()
                .filter(o -> o.status() == OrderStatus.PAID)
                .collect(Collectors.groupingBy(
                        ParsedOrder::product,
                        Collectors.reducing(BigDecimal.ZERO, ParsedOrder::amount, BigDecimal::add)));

        return totals.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed()
                        .thenComparing(Map.Entry.<String, BigDecimal>comparingByKey()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (first, second) -> first,
                        LinkedHashMap::new));
    }
}
