import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class StreamPractice {

    record Item(String category, BigDecimal price, boolean inStock) { }

    // Technique 1: one reusable method instead of copy-pasting the same stream.
    static BigDecimal totalPrice(List<Item> items, boolean inStock) {
        return items.stream()
                .filter(i -> i.inStock() == inStock)
                .map(Item::price)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public static void main(String[] args) {
        List<Item> items = List.of(
                new Item("fruit", new BigDecimal("10.50"), true),
                new Item("fruit", new BigDecimal("4.25"), false),
                new Item("veg", new BigDecimal("3.00"), true),
                new Item("dairy", new BigDecimal("7.75"), true),
                new Item("veg", new BigDecimal("2.00"), true));

        System.out.println("In stock total    : " + totalPrice(items, true));
        System.out.println("Out of stock total: " + totalPrice(items, false));

        // Technique 2: group by a key and add up a value; TreeMap keeps keys sorted.
        Map<String, BigDecimal> byCategory = items.stream()
                .collect(Collectors.groupingBy(
                        Item::category,
                        TreeMap::new,
                        Collectors.reducing(BigDecimal.ZERO, Item::price, BigDecimal::add)));
        System.out.println("By category (A-Z): " + byCategory);

        // Technique 3: sort the map entries by value, highest first.
        System.out.println("By category (highest first):");
        byCategory.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .forEach(e -> System.out.println("  " + e.getKey() + " -> " + e.getValue()));
    }
}
