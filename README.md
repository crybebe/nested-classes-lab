# Вкладені, внутрішні та анонімні класи в Java

Лабораторна робота: внутрішній клас, статичний вкладений клас, анонімний клас vs лямбда.

## Структура
- `src/ua/edu/nested/ShoppingCart.java` - зовнішній клас, `CartAnalyzer` (inner), `PriceUtils` (static nested), анонімні класи
- `src/ua/edu/nested/DiscountPolicy.java` - функціональний інтерфейс
- `src/ua/edu/nested/Item.java` - модель товару
- `src/ua/edu/nested/Main.java` - демонстрація
- `src/ua/edu/nested/Tests.java` - тести без зовнішніх залежностей
- `docs/output.txt` - приклад виводу

## Запуск (потрібен JDK 11+)
- Linux/macOS: `./run.sh`
- Windows: `run.bat`

Вручну:
```
mkdir out
javac -encoding UTF-8 -d out src/ua/edu/nested/*.java
java -cp out ua.edu.nested.Main
java -cp out ua.edu.nested.Tests
```
