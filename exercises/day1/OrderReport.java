import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Stream;


public class OrderReport {

    // The only statuses we accept.
    enum Status { PAID, PENDING, CANCELLED, REFUNDED }

    // An immutable data holder: one valid order.
    record Order(String orderId, String product, BigDecimal amount, Status status, LocalDate orderDate) { }

    // The outcome of parsing one line: either an Order or an error message.
    record RowResult(Order order, String error) {

        static RowResult ok(Order order) {
            return new RowResult(order, null);
        }

        static RowResult fail(String error) {
            return new RowResult(null, error);
        }

        boolean isValid() {
            return error == null;
        }
    }

    static RowResult parseLine(String line) {
        // The -1 keeps empty trailing fields, so "a,b,,," gives 5 parts, not 2.
        String[] parts = line.split(",", -1);
        if (parts.length != 5) {
            return RowResult.fail("expected 5 columns but found " + parts.length);
        }

        String orderId = parts[0].trim();
        String product = parts[1].trim();
        String amountText = parts[2].trim();
        String statusText = parts[3].trim();
        String dateText = parts[4].trim();

        if (orderId.isEmpty()) {
            return RowResult.fail("order_id is missing");
        }
        if (product.isEmpty()) {
            return RowResult.fail("product is missing");
        }

        BigDecimal amount;
        try {
            amount = new BigDecimal(amountText);
        } catch (NumberFormatException e) {
            return RowResult.fail("amount is not a number: '" + amountText + "'");
        }
        if (amount.signum() <= 0) {
            return RowResult.fail("amount must be greater than zero: " + amountText);
        }

        Status status;
        try {
            status = Status.valueOf(statusText.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return RowResult.fail("invalid status: '" + statusText + "'");
        }

        LocalDate orderDate;
        try {
            orderDate = LocalDate.parse(dateText);
        } catch (DateTimeParseException e) {
            return RowResult.fail("invalid date (expected yyyy-MM-dd): '" + dateText + "'");
        }

        return RowResult.ok(new Order(orderId, product, amount, status, orderDate));
    }

               static BigDecimal totalFor(List<Order> orders, Status status) {
        return orders.stream()
                .filter(o -> o.status() == status)
                .map(Order::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    public static void main(String[] args) throws IOException {
        Path file = Path.of(args.length > 0 ? args[0] : "orders.csv");

        List<String> lines;
        try (Stream<String> stream = Files.lines(file)) {
            lines = stream.skip(1).toList(); // skip(1) drops the header row
        }

        Set<String> seenIds = new HashSet<>();
        List<Order> accepted = new ArrayList<>();
        int rejected = 0;
        int duplicates = 0;
        int lineNumber = 1; // the header was line 1

        for (String line : lines) {
            lineNumber++;
            RowResult result = parseLine(line);

            if (!result.isValid()) {
                rejected++;
                System.out.println("Line " + lineNumber + " rejected: " + result.error());
                continue;
            }

            Order order = result.order();
            if (!seenIds.add(order.orderId())) {
                duplicates++;
                System.out.println("Line " + lineNumber + " duplicate: order " + order.orderId());
                continue;
            }

            accepted.add(order);
        }

        long paidCount = accepted.stream()
                .filter(o -> o.status() == Status.PAID)
                .count();

        BigDecimal paidTotal = accepted.stream()
                .filter(o -> o.status() == Status.PAID)
                .map(Order::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        System.out.println();
        System.out.println("Data rows : " + lines.size());
        System.out.println("Accepted  : " + accepted.size());
        System.out.println("Rejected  : " + rejected);
        System.out.println("Duplicates: " + duplicates);
        System.out.println("PAID      : " + paidCount + " orders, "
                + paidTotal.setScale(2, RoundingMode.HALF_EVEN));

                      // ===== YOUR TASKS GO BELOW THIS LINE =====
        System.out.println("PENDING   : " + totalFor(accepted, Status.PENDING).setScale(2, RoundingMode.HALF_EVEN));
        System.out.println("CANCELLED : " + totalFor(accepted, Status.CANCELLED).setScale(2, RoundingMode.HALF_EVEN));
        System.out.println("REFUNDED  : " + totalFor(accepted, Status.REFUNDED).setScale(2, RoundingMode.HALF_EVEN));

        BigDecimal netRevenue = paidTotal.subtract(totalFor(accepted, Status.REFUNDED));
        System.out.println("NET       : " + netRevenue.setScale(2, RoundingMode.HALF_EVEN));
    }
}

