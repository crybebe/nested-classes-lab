package ua.edu.nested;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Зовнішній клас «Кошик покупок».
 * Містить:
 *  1) внутрішній (inner) клас CartAnalyzer  - працює зі станом конкретного кошика;
 *  2) статичний вкладений клас PriceUtils   - утилітні задачі без доступу до стану екземпляра;
 *  3) методи, що демонструють анонімні класи та їх порівняння з лямбда-виразами.
 */
public class ShoppingCart {

    /** Статична константа зовнішнього класу (доступна й для static nested класу). */
    private static final String CURRENCY = "UAH";

    private final String owner;
    private final List<Item> items = new ArrayList<>();
    private int discountPercent;
    private int modCount; // лічильник змін кошика

    public ShoppingCart(String owner, int discountPercent) {
        this.owner = owner;
        this.discountPercent = discountPercent;
    }

    public void addItem(Item item) {
        items.add(item);
        modCount++;
    }

    public void setDiscountPercent(int discountPercent) {
        this.discountPercent = discountPercent;
        modCount++;
    }

    public List<Item> getItems() {
        return Collections.unmodifiableList(items);
    }

    public String getOwner() { return owner; }

    // =====================================================================
    // ЗАВДАННЯ 1. ВНУТРІШНІЙ КЛАС (non-static inner class)
    // =====================================================================

    /**
     * Внутрішній клас прив'язаний до конкретного екземпляра ShoppingCart
     * і напряму читає його приватний стан: items, owner, discountPercent, modCount.
     */
    public class CartAnalyzer {
        /** Знімок лічильника змін на момент створення аналізатора. */
        private final int modCountAtCreation = ShoppingCart.this.modCount;

        /** Сума без знижки - використовує items зовнішнього класу. */
        public double subtotal() {
            double sum = 0;
            for (Item item : items) {          // items - поле зовнішнього класу
                sum += item.getLineTotal();
            }
            return sum;
        }

        /** Сума зі знижкою - використовує discountPercent зовнішнього класу + PriceUtils. */
        public double totalWithDiscount() {
            return PriceUtils.applyPercentDiscount(subtotal(), discountPercent);
        }

        /** Найдорожча позиція в кошику. */
        public Optional<Item> mostExpensiveItem() {
            Item best = null;
            for (Item item : items) {
                if (best == null || item.getPrice() > best.getPrice()) {
                    best = item;
                }
            }
            return Optional.ofNullable(best);
        }

        /** Чи змінювався кошик після створення цього аналізатора. */
        public boolean isOutdated() {
            return modCountAtCreation != modCount;
        }

        /** Явне звернення до зовнішнього екземпляра через ShoppingCart.this. */
        public String report() {
            return "Кошик користувача '" + ShoppingCart.this.owner + "': "
                    + items.size() + " поз., без знижки "
                    + PriceUtils.format(subtotal()) + ", зі знижкою "
                    + discountPercent + "% = " + PriceUtils.format(totalWithDiscount());
        }
    }

    /** Фабричний метод: створює аналізатор, прив'язаний до this. */
    public CartAnalyzer analyzer() {
        return new CartAnalyzer();
    }

    // =====================================================================
    // ЗАВДАННЯ 2. СТАТИЧНИЙ ВКЛАДЕНИЙ КЛАС (static nested class)
    // =====================================================================

    /**
     * Статичний вкладений клас з утилітними методами.
     * НЕ має доступу до нестатичних полів (items, owner...), бо не прив'язаний до екземпляра.
     * Може використовувати лише статичні члени зовнішнього класу (наприклад CURRENCY).
     * Екземпляр створювати не потрібно: new ShoppingCart.PriceUtils() не має сенсу.
     */
    public static class PriceUtils {

        private PriceUtils() { /* утилітний клас: заборона створення об'єктів */ }

        /** Округлення до 2 знаків після коми. */
        public static double round2(double value) {
            return Math.round(value * 100.0) / 100.0;
        }

        /** Застосування відсоткової знижки. */
        public static double applyPercentDiscount(double amount, int percent) {
            if (percent < 0 || percent > 100) {
                throw new IllegalArgumentException("Відсоток має бути в межах 0..100: " + percent);
            }
            return round2(amount * (100 - percent) / 100.0);
        }

        /** Форматування ціни з валютою (CURRENCY - private static зовнішнього класу). */
        public static String format(double amount) {
            return String.format(Locale.US, "%.2f %s", amount, CURRENCY);
        }

        /** Перевірка коректності ціни. */
        public static boolean isValidPrice(double price) {
            return price >= 0 && !Double.isNaN(price) && !Double.isInfinite(price);
        }

        // Помилка компіляції, якщо розкоментувати:
        // public static int count() { return items.size(); } // non-static 'items' зі static контексту
    }

    // =====================================================================
    // ЗАВДАННЯ 3. АНОНІМНІ КЛАСИ vs ЛЯМБДА-ВИРАЗИ
    // =====================================================================

    /** Повертає суму після застосування довільної політики знижки. */
    public double totalWith(DiscountPolicy policy) {
        return PriceUtils.round2(policy.apply(analyzer().subtotal()));
    }

    /** Сортування за ціною: АНОНІМНИЙ клас, що перевизначає compare() одноразово. */
    public List<Item> sortedByPriceAnonymous() {
        List<Item> copy = new ArrayList<>(items);
        copy.sort(new Comparator<Item>() {
            @Override
            public int compare(Item a, Item b) {
                return Double.compare(a.getPrice(), b.getPrice());
            }
        });
        return copy;
    }

    /** Те саме сортування, але ЛЯМБДОЮ. */
    public List<Item> sortedByPriceLambda() {
        List<Item> copy = new ArrayList<>(items);
        copy.sort((a, b) -> Double.compare(a.getPrice(), b.getPrice()));
        return copy;
    }

    /** Різниця в значенні this: анонімний клас має власний this, лямбда - this зовнішнього класу. */
    public void demonstrateThis() {
        Runnable anonymous = new Runnable() {
            @Override
            public void run() {
                System.out.println("  анонімний клас: this = " + this.getClass().getName());
            }
        };
        Runnable lambda = () ->
                System.out.println("  лямбда:         this = " + this.getClass().getName());
        anonymous.run();
        lambda.run();
    }
}
