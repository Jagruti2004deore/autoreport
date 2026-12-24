package com.autoreport.core.analytics;

import static org.assertj.core.api.Assertions.assertThat;

import com.autoreport.core.OrdersCsvFixture;
import com.autoreport.core.ingestion.OrderStatus;
import com.autoreport.core.ingestion.ParsedOrder;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class SalesCalculatorTest {

    private final List<ParsedOrder> accepted = OrdersCsvFixture.accepted();

    @Test
    void totalsByStatus_matchExpectedResults() {
        assertThat(SalesCalculator.countFor(accepted, OrderStatus.PAID)).isEqualTo(15);
        assertThat(SalesCalculator.totalFor(accepted, OrderStatus.PAID)).isEqualByComparingTo("261003.00");

        assertThat(SalesCalculator.countFor(accepted, OrderStatus.PENDING)).isEqualTo(4);
        assertThat(SalesCalculator.totalFor(accepted, OrderStatus.PENDING)).isEqualByComparingTo("20500.50");

        assertThat(SalesCalculator.countFor(accepted, OrderStatus.CANCELLED)).isEqualTo(2);
        assertThat(SalesCalculator.totalFor(accepted, OrderStatus.CANCELLED)).isEqualByComparingTo("57000.00");

        assertThat(SalesCalculator.countFor(accepted, OrderStatus.REFUNDED)).isEqualTo(2);
        assertThat(SalesCalculator.totalFor(accepted, OrderStatus.REFUNDED)).isEqualByComparingTo("4500.75");
    }

    @Test
    void netRevenue_isPaidMinusRefunded() {
        assertThat(SalesCalculator.netRevenue(accepted)).isEqualByComparingTo("256502.25");
    }

    @Test
    void paidRevenuePerDay_matchesExpectedResults() {
        Map<LocalDate, BigDecimal> perDay = SalesCalculator.paidRevenuePerDay(accepted);

        assertThat(perDay).hasSize(7);
        assertThat(perDay.get(LocalDate.of(2026, 12, 1))).isEqualByComparingTo("51000.00");
        assertThat(perDay.get(LocalDate.of(2026, 12, 2))).isEqualByComparingTo("16000.50");
        assertThat(perDay.get(LocalDate.of(2026, 12, 3))).isEqualByComparingTo("5500.75");
        assertThat(perDay.get(LocalDate.of(2026, 12, 4))).isEqualByComparingTo("63000.50");
        assertThat(perDay.get(LocalDate.of(2026, 12, 5))).isEqualByComparingTo("6000.75");
        assertThat(perDay.get(LocalDate.of(2026, 12, 6))).isEqualByComparingTo("53000.00");
        assertThat(perDay.get(LocalDate.of(2026, 12, 7))).isEqualByComparingTo("66500.50");
    }

    @Test
    void paidRevenuePerProduct_isSortedHighestFirst() {
        Map<String, BigDecimal> perProduct = SalesCalculator.paidRevenuePerProduct(accepted);

        assertThat(perProduct.keySet())
                .containsExactly("Laptop", "Monitor", "Headphones", "Webcam", "Mouse", "Keyboard");
        assertThat(perProduct.get("Laptop")).isEqualByComparingTo("199000.00");
        assertThat(perProduct.get("Monitor")).isEqualByComparingTo("45001.50");
        assertThat(perProduct.get("Headphones")).isEqualByComparingTo("7001.50");
        assertThat(perProduct.get("Webcam")).isEqualByComparingTo("5000.00");
        assertThat(perProduct.get("Mouse")).isEqualByComparingTo("3000.00");
        assertThat(perProduct.get("Keyboard")).isEqualByComparingTo("2000.00");
    }

    @Test
    void dailyAndProductTotals_bothAddUpToPaidTotal() {
        BigDecimal paidTotal = SalesCalculator.totalFor(accepted, OrderStatus.PAID);

        BigDecimal dailySum = SalesCalculator.paidRevenuePerDay(accepted).values().stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal productSum = SalesCalculator.paidRevenuePerProduct(accepted).values().stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertThat(dailySum).isEqualByComparingTo(paidTotal);
        assertThat(productSum).isEqualByComparingTo(paidTotal);
    }
}
