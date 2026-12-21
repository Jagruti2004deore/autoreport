import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class CollectionsDemo {

    // A normal class: equals and hashCode are NOT written.
    static class PlainId {
        final String value;

        PlainId(String value) {
            this.value = value;
        }
    }

    // The same class, with equals and hashCode written correctly.
    static class ProperId {
        final String value;

        ProperId(String value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof ProperId other)) {
                return false;
            }
            return Objects.equals(value, other.value);
        }

        @Override
        public int hashCode() {
            return Objects.hash(value);
        }
    }

    // A record gets equals and hashCode automatically, using ALL fields.
    record OrderRow(String orderId, String status) { }

    public static void main(String[] args) {
        // 1. Without equals/hashCode: same content, still treated as different.
        Set<PlainId> plain = new HashSet<>();
        plain.add(new PlainId("101"));
        plain.add(new PlainId("101"));
        System.out.println("PlainId set size : " + plain.size());

        // 2. With equals/hashCode: same content, treated as the same.
        Set<ProperId> proper = new HashSet<>();
        proper.add(new ProperId("101"));
        proper.add(new ProperId("101"));
        System.out.println("ProperId set size: " + proper.size());

        // 3. Records compare ALL fields.
        OrderRow first = new OrderRow("103", "PENDING");
        OrderRow second = new OrderRow("103", "PAID");
        OrderRow third = new OrderRow("103", "PENDING");
        System.out.println("first equals second: " + first.equals(second));
        System.out.println("first equals third : " + first.equals(third));

        Set<OrderRow> rows = new HashSet<>(List.of(first, second, third));
        System.out.println("Set<OrderRow> size : " + rows.size());

        // 4. Deduplicate by BUSINESS KEY (orderId only): first one wins.
        Map<String, OrderRow> firstWins = new LinkedHashMap<>();
        for (OrderRow row : List.of(first, second, third)) {
            OrderRow existing = firstWins.putIfAbsent(row.orderId(), row);
            if (existing != null) {
                System.out.println("duplicate id " + row.orderId()
                        + " ignored (kept status " + existing.status() + ")");
            }
        }
        System.out.println(firstWins);
    }
}
