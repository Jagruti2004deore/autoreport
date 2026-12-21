import java.math.BigDecimal;

public class BigDecimalDemo {

    public static void main(String[] args) {
        // 1. The problem with double
        System.out.println(0.1 + 0.2);

        // 2. The correct way: BigDecimal created from a String
        BigDecimal a = new BigDecimal("0.1");
        BigDecimal b = new BigDecimal("0.2");
        System.out.println(a.add(b));

        // 3. The trap: BigDecimal created from a double
        System.out.println(new BigDecimal(0.1));

        // 4. equals() vs compareTo()
        BigDecimal two = new BigDecimal("2.0");
        BigDecimal twoWithMoreDecimals = new BigDecimal("2.00");
        System.out.println(two.equals(twoWithMoreDecimals));
        System.out.println(two.compareTo(twoWithMoreDecimals) == 0);
    }
}
