package com.autoreport.core.ingestion;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class OrderCsvParser {

    static final String EXPECTED_HEADER = "order_id,product,amount,status,order_date";

    // Parses a whole file (header + data lines). Throws only if the FILE is unusable.
    public ImportSummary parse(List<String> lines) {
        if (lines == null || lines.isEmpty()) {
            throw new InvalidFileException("file is empty");
        }

        String header = lines.get(0).trim();
        if (!header.equalsIgnoreCase(EXPECTED_HEADER)) {
            throw new InvalidFileException(
                    "unexpected header '" + header + "', expected '" + EXPECTED_HEADER + "'");
        }

        List<String> dataLines = lines.subList(1, lines.size());

        // Key = orderId. LinkedHashMap keeps file order; putIfAbsent makes "first one wins".
        Map<String, ParsedOrder> acceptedById = new LinkedHashMap<>();
        List<String> rowErrors = new ArrayList<>();
        int identicalDuplicates = 0;
        int changedDuplicates = 0;
        int lineNumber = 1; // the header was line 1

        for (String line : dataLines) {
            lineNumber++;
            Result<ParsedOrder> result = parseLine(line);

            if (!result.isValid()) {
                rowErrors.add("Line " + lineNumber + ": " + result.error());
                continue;
            }

            ParsedOrder order = result.value();
            ParsedOrder existing = acceptedById.putIfAbsent(order.orderId(), order);

            if (existing != null) {
                if (sameContent(existing, order)) {
                    identicalDuplicates++;
                } else {
                    changedDuplicates++;
                }
            }
        }

        return new ImportSummary(
                new ArrayList<>(acceptedById.values()),
                rowErrors,
                dataLines.size(),
                identicalDuplicates,
                changedDuplicates);
    }

    // Parses ONE line. Bad rows are returned as a failed Result, never thrown.
    public static Result<ParsedOrder> parseLine(String line) {
        // The -1 keeps empty trailing fields, so "a,b,,," gives 5 parts, not 2.
        String[] parts = line.split(",", -1);
        if (parts.length != 5) {
            return Result.fail("expected 5 columns but found " + parts.length);
        }

        String orderId = parts[0].trim();
        String product = parts[1].trim();
        String amountText = parts[2].trim();
        String statusText = parts[3].trim();
        String dateText = parts[4].trim();

        if (orderId.isEmpty()) {
            return Result.fail("order_id is missing");
        }
        if (product.isEmpty()) {
            return Result.fail("product is missing");
        }

        BigDecimal amount;
        try {
            amount = new BigDecimal(amountText);
        } catch (NumberFormatException e) {
            return Result.fail("amount is not a number: '" + amountText + "'");
        }
        if (amount.signum() <= 0) {
            return Result.fail("amount must be greater than zero: " + amountText);
        }

        OrderStatus status;
        try {
            status = OrderStatus.valueOf(statusText.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return Result.fail("invalid status: '" + statusText + "'");
        }

        LocalDate orderDate;
        try {
            orderDate = LocalDate.parse(dateText);
        } catch (DateTimeParseException e) {
            return Result.fail("invalid date (expected yyyy-MM-dd): '" + dateText + "'");
        }

        return Result.ok(new ParsedOrder(orderId, product, amount, status, orderDate));
    }

    // Compares amounts with compareTo, so 10.0 and 10.00 count as the same amount.
    private static boolean sameContent(ParsedOrder a, ParsedOrder b) {
        return a.product().equals(b.product())
                && a.amount().compareTo(b.amount()) == 0
                && a.status() == b.status()
                && a.orderDate().equals(b.orderDate());
    }
}
