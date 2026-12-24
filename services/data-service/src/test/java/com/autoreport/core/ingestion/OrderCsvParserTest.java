package com.autoreport.core.ingestion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.autoreport.core.OrdersCsvFixture;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class OrderCsvParserTest {

    private final OrderCsvParser parser = new OrderCsvParser();

    @Test
    void parseLine_validRow_returnsOrder() {
        Result<ParsedOrder> result = OrderCsvParser.parseLine("101,Laptop,50000.00,PAID,2026-12-01");

        assertThat(result.isValid()).isTrue();
        ParsedOrder order = result.value();
        assertThat(order.orderId()).isEqualTo("101");
        assertThat(order.product()).isEqualTo("Laptop");
        assertThat(order.amount()).isEqualByComparingTo("50000.00");
        assertThat(order.status()).isEqualTo(OrderStatus.PAID);
        assertThat(order.orderDate()).isEqualTo(LocalDate.of(2026, 12, 1));
    }

    @Test
    void parseLine_trimsSpacesAndIgnoresStatusCase() {
        Result<ParsedOrder> result =
                OrderCsvParser.parseLine(" 126 , Laptop , 49000.00 , paid , 2026-12-07 ");

        assertThat(result.isValid()).isTrue();
        assertThat(result.value().orderId()).isEqualTo("126");
        assertThat(result.value().product()).isEqualTo("Laptop");
        assertThat(result.value().status()).isEqualTo(OrderStatus.PAID);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "126,Mouse,1000.00 | expected 5 columns",
            ",Mouse,1000.00,PAID,2026-12-01 | order_id is missing",
            "123,,1500.00,PAID,2026-12-07 | product is missing",
            "124,Webcam,abc,PAID,2026-12-07 | amount is not a number",
            "121,Mouse,-500.00,PAID,2026-12-07 | must be greater than zero",
            "122,Keyboard,2000.00,SHIPPED,2026-12-07 | invalid status",
            "125,Mouse,1000.00,PAID,07-12-2026 | invalid date"
    })
    void parseLine_invalidRow_isRejectedWithReason(String line, String expectedReason) {
        Result<ParsedOrder> result = OrderCsvParser.parseLine(line);

        assertThat(result.isValid()).isFalse();
        assertThat(result.error()).contains(expectedReason);
    }

    @Test
    void parse_wrongHeader_throwsInvalidFileException() {
        assertThatThrownBy(() -> parser.parse(List.of("a,b,c")))
                .isInstanceOf(InvalidFileException.class)
                .hasMessageContaining("unexpected header");
    }

    @Test
    void parse_emptyFile_throwsInvalidFileException() {
        assertThatThrownBy(() -> parser.parse(List.of()))
                .isInstanceOf(InvalidFileException.class)
                .hasMessageContaining("empty");
    }

    @Test
    void parse_duplicates_distinguishIdenticalFromChanged() {
        List<String> lines = List.of(
                "order_id,product,amount,status,order_date",
                "1,Pen,10.0,PAID,2026-12-01",
                "1,Pen,10.00,PAID,2026-12-01",
                "1,Pen,10.00,REFUNDED,2026-12-01");

        ImportSummary summary = parser.parse(lines);

        assertThat(summary.accepted()).hasSize(1);
        assertThat(summary.accepted().get(0).status()).isEqualTo(OrderStatus.PAID);
        assertThat(summary.identicalDuplicates()).isEqualTo(1);
        assertThat(summary.changedDuplicates()).isEqualTo(1);
    }

    @Test
    void parse_ordersCsv_matchesExpectedResults() {
        ImportSummary summary = parser.parse(OrdersCsvFixture.lines());

        assertThat(summary.dataRows()).isEqualTo(30);
        assertThat(summary.accepted()).hasSize(23);
        assertThat(summary.rejected()).isEqualTo(5);
        assertThat(summary.duplicates()).isEqualTo(2);
        assertThat(summary.identicalDuplicates()).isEqualTo(1);
        assertThat(summary.changedDuplicates()).isEqualTo(1);
        assertThat(summary.rowErrors().get(0)).startsWith("Line 23:");
    }
}
