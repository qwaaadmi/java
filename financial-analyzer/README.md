# Фінансовий аналізатор (Практична робота 2)

Консольна програма читає банківські транзакції з CSV (URL або локальний файл) і будує звіти.

## Стек
Java 21 · Maven · Lombok · JUnit 5

## Структура
| Клас | Призначення |
|------|-------------|
| `Transaction` | Модель транзакції (Lombok: `@Getter @Setter @AllArgsConstructor @ToString`) |
| `TransactionCSVReader` | `abstract`, статичні методи: читання з URL/файлу та розбір рядків (`parse`) |
| `TransactionAnalyzer` | `abstract`, статичні методи: баланс, підрахунок за місяць, топ-10 витрат, витрати за період, суми за категоріями і місяцями |
| `TransactionReportGenerator` | `abstract`, статичні методи: звіти та текстові діаграми з `*` (1 символ = 1000 грн) |
| `Main` | Лише читає дані й запускає аналіз та звіти |

Три останні класи не мають стану, тому оголошені `abstract` зі статичними методами: екземпляри створити неможливо, список транзакцій передається параметром.

## Самостійна робота
- тести: читання CSV (`TransactionCSVReaderTest`), топ-10 витрат (`TransactionAnalyzerTest`);
- найбільша і найменша витрата за період (`findLargestExpense`, `findSmallestExpense`);
- звіт з витратами по категоріях і по місяцях у вигляді діаграми з `*`.

## Запуск
Дані за замовчуванням: `https://informer.com.ua/dut/java/pr2.csv`. Інше джерело передається першим аргументом
(у `data/pr2-sample.csv` лежить невеликий зразок із презентації).

```bash
mvn test
mvn compile exec:java -Dexec.mainClass=dut.pd3.practics.practic_2.Main -Dexec.args="data/pr2-sample.csv"
```
У IntelliJ: відкрити `pom.xml`, запустити `Main` (за потреби: Run → Edit Configurations → Program arguments).
