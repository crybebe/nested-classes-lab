package ua.edu.nested;

import java.util.List;

/** Мінімальний набір тестів без зовнішніх залежностей (JUnit не потрібен). */
public class Tests {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.setOut(new java.io.PrintStream(System.out, true, java.nio.charset.StandardCharsets.UTF_8));
        testInnerClassSubtotal();
        testInnerClassSeesOuterState();
        testInnerClassMostExpensive();
        testStaticNestedRound();
        testStaticNestedDiscount();
        testStaticNestedInvalidPercent();
        testStaticNestedFormat();
        testAnonymousEqualsLambdaSorting();
        testAnonymousPolicyKeepsState();
        testLambdaPolicy();

        System.out.println("--------------------------------");
        System.out.println("Пройдено: " + passed + ", провалено: " + failed);
        if (failed > 0) System.exit(1);
    }

    private static ShoppingCart sample() {
        ShoppingCart c = new ShoppingCart("Test", 10);
        c.addItem(new Item("A", 100.0, 2));  // 200
        c.addItem(new Item("B", 50.0, 1));   // 50
        c.addItem(new Item("C", 300.0, 1));  // 300
        return c;
    }

    private static void testInnerClassSubtotal() {
        check("Inner: subtotal = 550", sample().analyzer().subtotal() == 550.0);
    }

    private static void testInnerClassSeesOuterState() {
        ShoppingCart c = sample();
        ShoppingCart.CartAnalyzer a = c.analyzer();
        boolean before = a.isOutdated();
        c.addItem(new Item("D", 10, 1));
        check("Inner: бачить зміну стану зовнішнього об'єкта", !before && a.isOutdated());
        check("Inner: totalWithDiscount (10%) = 504.0", a.totalWithDiscount() == 504.0);
    }

    private static void testInnerClassMostExpensive() {
        check("Inner: найдорожчий = C",
                sample().analyzer().mostExpensiveItem().get().getName().equals("C"));
    }

    private static void testStaticNestedRound() {
        check("Static nested: round2(2.345..)", ShoppingCart.PriceUtils.round2(2.3456) == 2.35);
    }

    private static void testStaticNestedDiscount() {
        check("Static nested: знижка 25% від 200 = 150",
                ShoppingCart.PriceUtils.applyPercentDiscount(200, 25) == 150.0);
    }

    private static void testStaticNestedInvalidPercent() {
        boolean thrown = false;
        try {
            ShoppingCart.PriceUtils.applyPercentDiscount(100, -1);
        } catch (IllegalArgumentException e) {
            thrown = true;
        }
        check("Static nested: некоректний відсоток -> виняток", thrown);
    }

    private static void testStaticNestedFormat() {
        check("Static nested: format", ShoppingCart.PriceUtils.format(5).equals("5.00 UAH"));
    }

    private static void testAnonymousEqualsLambdaSorting() {
        ShoppingCart c = sample();
        List<Item> a = c.sortedByPriceAnonymous();
        List<Item> l = c.sortedByPriceLambda();
        boolean same = a.size() == l.size();
        for (int i = 0; same && i < a.size(); i++) same = a.get(i) == l.get(i);
        check("Anonymous == Lambda для сортування", same);
        check("Сортування: перший = B (50)", a.get(0).getName().equals("B"));
    }

    private static void testAnonymousPolicyKeepsState() {
        final int[] counter = {0};
        DiscountPolicy p = new DiscountPolicy() {
            private int calls = 0;
            @Override public double apply(double amount) { calls++; counter[0] = calls; return amount; }
        };
        ShoppingCart c = sample();
        c.totalWith(p);
        c.totalWith(p);
        check("Anonymous: зберігає власний стан (calls = 2)", counter[0] == 2);
    }

    private static void testLambdaPolicy() {
        DiscountPolicy half = amount -> amount / 2;
        check("Lambda: totalWith(half) = 275", sample().totalWith(half) == 275.0);
        check("Lambda: default describe() доступний", half.describe().length() > 0);
    }

    private static void check(String name, boolean condition) {
        if (condition) { passed++; System.out.println("[PASS] " + name); }
        else           { failed++; System.out.println("[FAIL] " + name); }
    }
}
