package ua.edu.nested;

/**
 * Функціональний інтерфейс: політика знижки.
 * Має один абстрактний метод, тому його можна реалізувати і анонімним класом, і лямбдою.
 */
@FunctionalInterface
public interface DiscountPolicy {

    /** Повертає суму після застосування знижки. */
    double apply(double amount);

    /** Необов'язковий метод з реалізацією за замовчуванням. */
    default String describe() {
        return "Політика знижки без опису";
    }
}
