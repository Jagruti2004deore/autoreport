import java.util.List;

public class GenericsDemo {

    // A generic record: T is a placeholder for any type.
    record Box<T>(T content) { }

    // A generic method: T is decided by the arguments you pass in.
    static <T> T firstOrDefault(List<T> items, T fallback) {
        return items.isEmpty() ? fallback : items.get(0);
    }

    public static void main(String[] args) {
        Box<String> name = new Box<>("Laptop");
        Box<Integer> quantity = new Box<>(3);

        String text = name.content();    // no cast needed
        int number = quantity.content(); // no cast needed
        System.out.println(text + " x " + number);

        System.out.println(firstOrDefault(List.of("a", "b"), "none"));
        System.out.println(firstOrDefault(List.<String>of(), "none"));
    }
}
