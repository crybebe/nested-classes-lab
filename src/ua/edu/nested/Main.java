package ua.edu.nested;

import java.util.Comparator;
import java.util.List;

/** Демонстраційна програма до лабораторної роботи. */
public class Main {

    public static void main(String[] args) {
        System.setOut(new java.io.PrintStream(System.out, true, java.nio.charset.StandardCharsets.UTF_8));
        ShoppingCart cart = new ShoppingCart("Іван", 10);
        cart.addItem(new Item("Ноутбук", 25000.00, 1));
        cart.addItem(new Item("Миша", 750.50, 2));
        cart.addItem(new Item("Клавіатура", 1800.00, 1));

        demoInnerClass(cart);
        demoStaticNested();
        demoAnonymousVsLambda(cart);
    }

    // ---------------- Завдання 1 ----------------
    private static void demoInnerClass(ShoppingCart cart) {
        section("ЗАВДАННЯ 1. Внутрішній клас (CartAnalyzer)");

        // Спосіб 1: через фабричний метод зовнішнього класу
        ShoppingCart.CartAnalyzer analyzer = cart.analyzer();
        // Спосіб 2: синтаксис outer.new Inner() - потрібен існуючий екземпляр зовнішнього класу
        ShoppingCart.CartAnalyzer analyzer2 = cart.new CartAnalyzer();

        System.out.println(analyzer.report());
        System.out.println("Найдорожча позиція: " + analyzer.mostExpensiveItem().orElse(null));
        System.out.println("Аналізатор застарів? " + analyzer.isOutdated());

        System.out.println("-> змінюємо кошик: додаємо товар і знижку 20%");
        cart.addItem(new Item("Навушники", 3200.00, 1));
        cart.setDiscountPercent(20);

        System.out.println("Аналізатор застарів? " + analyzer.isOutdated()
                + " (бачить зміни стану зовнішнього об'єкта)");
        System.out.println(analyzer.report());
        System.out.println("analyzer2 (інший об'єкт того ж кошика) дає той самий підсумок: "
                + ShoppingCart.PriceUtils.format(analyzer2.totalWithDiscount()));

        // Інший кошик -> інший незалежний аналізатор
        ShoppingCart other = new ShoppingCart("Марія", 0);
        other.addItem(new Item("Книга", 300.00, 3));
        System.out.println(other.analyzer().report());
    }

    // ---------------- Завдання 2 ----------------
    private static void demoStaticNested() {
        section("ЗАВДАННЯ 2. Статичний вкладений клас (PriceUtils)");

        // Виклик БЕЗ створення екземпляра ShoppingCart
        System.out.println("round2(12.3456)            = "
                + ShoppingCart.PriceUtils.round2(12.3456));
        System.out.println("applyPercentDiscount(1000, 15) = "
                + ShoppingCart.PriceUtils.applyPercentDiscount(1000, 15));
        System.out.println("format(1234.5)             = "
                + ShoppingCart.PriceUtils.format(1234.5));
        System.out.println("isValidPrice(-5)           = "
                + ShoppingCart.PriceUtils.isValidPrice(-5));
        System.out.println("isValidPrice(99.99)        = "
                + ShoppingCart.PriceUtils.isValidPrice(99.99));

        try {
            ShoppingCart.PriceUtils.applyPercentDiscount(100, 150);
        } catch (IllegalArgumentException e) {
            System.out.println("Очікувана помилка: " + e.getMessage());
        }
    }

    // ---------------- Завдання 3 ----------------
    private static void demoAnonymousVsLambda(ShoppingCart cart) {
        section("ЗАВДАННЯ 3. Анонімний клас vs лямбда-вираз");

        // 3.1 Comparator: анонімний клас та лямбда дають однаковий результат
        List<Item> byAnon = cart.sortedByPriceAnonymous();
        List<Item> byLambda = cart.sortedByPriceLambda();
        System.out.println("Сортування (анонімний клас): " + byAnon);
        System.out.println("Сортування (лямбда):         " + byLambda);
        System.out.println("Результати однакові? " + byAnon.toString().equals(byLambda.toString()));

        // 3.2 Власний інтерфейс DiscountPolicy: анонімний клас зі СТАНОМ і кількома методами
        DiscountPolicy anonymousPolicy = new DiscountPolicy() {
            private int calls = 0; // власне поле - у лямбди такого немає

            @Override
            public double apply(double amount) {
                calls++;
                System.out.println("  [anonymous] виклик №" + calls);
                return amount > 20000 ? amount - 1000 : amount;
            }

            @Override
            public String describe() { // перевизначення default-методу
                return "Знижка 1000 грн для замовлень понад 20000 (анонімний клас, зі станом)";
            }
        };

        // Те саме правило лямбдою - компактніше, але без полів і без describe()
        DiscountPolicy lambdaPolicy = amount -> amount > 20000 ? amount - 1000 : amount;

        System.out.println(anonymousPolicy.describe());
        System.out.println("Підсумок (anonymous): "
                + ShoppingCart.PriceUtils.format(cart.totalWith(anonymousPolicy)));
        System.out.println("Підсумок (anonymous, 2-й виклик): "
                + ShoppingCart.PriceUtils.format(cart.totalWith(anonymousPolicy)));
        System.out.println(lambdaPolicy.describe() + " <- default-метод, лямбда його не змінює");
        System.out.println("Підсумок (lambda): "
                + ShoppingCart.PriceUtils.format(cart.totalWith(lambdaPolicy)));

        // 3.3 Різниця в this
        System.out.println("Значення this всередині тіла:");
        cart.demonstrateThis();

        // 3.4 Імена згенерованих класів
        System.out.println("Клас анонімної політики: " + anonymousPolicy.getClass().getName());
        System.out.println("Лямбда є анонімним класом? isAnonymousClass = "
                + lambdaPolicy.getClass().isAnonymousClass());

        // 3.5 Comparator через анонімний клас у Main (одноразове перевизначення)
        Comparator<Item> byName = new Comparator<Item>() {
            @Override
            public int compare(Item a, Item b) {
                return a.getName().compareToIgnoreCase(b.getName());
            }
        };
        List<Item> sorted = new java.util.ArrayList<>(cart.getItems());
        sorted.sort(byName);
        System.out.println("Сортування за назвою (анонімний Comparator): " + sorted);
    }

    private static void section(String title) {
        System.out.println();
        System.out.println("==================================================");
        System.out.println(title);
        System.out.println("==================================================");
    }
}
