package ru.edu.pr06;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class SelfCheck {
    public static void main(String[] args) {
        if (args.length == 0) {
            runUnitTests();
        }
        else if (args[0].equalsIgnoreCase("csv")) {
            runDataDriven();
        }
        else if (args[0].equalsIgnoreCase("interactive")) {
            runInteractive();
        }
    }

    private static void runUnitTests() {
        int passed = 0;

        try {
            // ТЕСТЫ 1-6 (StockItem)
            System.out.println("--- Тесты 1-6 ---");

            // Тест 1
            StockItem item = new StockItem("NB-01", "Notebook", Category.COMPUTER, 12);
            check(item.getQuantity() == 12);
            passed++;

            // Тест 2
            try {
                new StockItem("X", "Y", Category.COMPUTER, -1);
                check(false);
            } catch (IllegalArgumentException e) { passed++; }

            // Тест 3
            item.increase(5);
            check(item.getQuantity() == 17);
            passed++;

            // Тест 4
            try {
                item.increase(-1);
                check(false);
            } catch (IllegalArgumentException e) { passed++; }

            // Тест 5
            item.decrease(5);
            check(item.getQuantity() == 12);
            passed++;

            // Тест 6 (Твой вариант 25: резерв 1)
            try {
                item.decrease(12);
                check(false);
            } catch (IllegalArgumentException e) { passed++; }
            // ТЕСТЫ 7-18 (Warehouse)
            System.out.println("--- Тесты 7-18 ---");
            Warehouse wh = new Warehouse();

            // Тест 7
            wh.addItem(new StockItem("NB-01", "Notebook", Category.COMPUTER, 12));
            check(wh.itemsCount() == 1);
            passed++;

            // Тест 8
            try {
                wh.addItem(new StockItem("NB-01", "Notebook 2", Category.COMPUTER, 5));
                check(false);
            } catch (IllegalArgumentException e) { passed++; }

            // Тест 9
            try {
                wh.addItem(null);
                check(false);
            } catch (IllegalArgumentException e) { passed++; }

            // Тест 10
            wh.receive("NB-01", 5);
            StockItem checkItem = wh.findByCategory(Category.COMPUTER).get(0);
            check(checkItem.getQuantity() == 17 && wh.movementsCount() == 1);
            passed++;

            // Тест 11
            try {
                wh.receive("XX-99", 5);
                check(false);
            } catch (IllegalArgumentException e) { passed++; }

            // Тест 12
            wh.issue("NB-01", 3);
            checkItem = wh.findByCategory(Category.COMPUTER).get(0);
            check(checkItem.getQuantity() == 14 && wh.movementsCount() == 2);
            passed++;

            // Тест 13
            try {
                wh.issue("NB-01", 100);
                check(false);
            } catch (IllegalArgumentException e) { passed++; }

            // Тест 14
            try {
                wh.issue("XX-99", 3);
                check(false);
            } catch (IllegalArgumentException e) { passed++; }

            wh.addItem(new StockItem("MN-01", "Monitor", Category.DISPLAY, 7));
            wh.addItem(new StockItem("KB-01", "Keyboard", Category.PERIPHERAL, 20));
            wh.addItem(new StockItem("MN-02", "Monitor 2", Category.DISPLAY, 5));

            // Тест 15
            List<StockItem> displays = wh.findByCategory(Category.DISPLAY);
            check(displays.size() == 2);
            passed++;

            // Тест 16
            List<StockItem> networks = wh.findByCategory(Category.NETWORK);
            check(networks.isEmpty());
            passed++;

            // Тест 17
            displays.clear();
            List<StockItem> displaysAgain = wh.findByCategory(Category.DISPLAY);
            check(displaysAgain.size() == 2);
            passed++;

            // Тест 18
            Map<Category, Integer> totals = wh.totalsByCategory();
            check(totals.get(Category.COMPUTER) == 14 &&
                    totals.get(Category.DISPLAY) == 12 &&
                    totals.get(Category.PERIPHERAL) == 20);
            passed++;

            // Тест Варианта 25
            Warehouse wh2 = new Warehouse();
            wh2.addItem(new StockItem("A-1", "One", Category.COMPUTER, 1));
            wh2.addItem(new StockItem("A-2", "Two", Category.COMPUTER, 5));
            List<StockItem> almostEmpty = wh2.addAlmostEmptyItems();
            check(almostEmpty.size() == 1 && almostEmpty.get(0).getCode().equals("A-1"));
            passed++;

            System.out.println("=== ВСЕ ТЕСТЫ ПРОЙДЕНЫ! ===");
            System.out.println("Пройдено проверок: " + passed);

        } catch (Exception e) {
            System.out.println("!!! ТЕСТ УПАЛ (проверьте логику методов) !!!");
        }
    }
    // ЧТЕНИЕ ИЗ ФАЙЛА (Data-Driven режим)
    private static void runDataDriven() {
        System.out.println("--- Запуск чтения data/sample.csv ---");
        Warehouse wh = new Warehouse();
        int successCount = 0;
        int skipCount = 0;

        try {
            List<String> lines = Files.readAllLines(Paths.get("starter_project/data/sample.csv"));
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i);
                if (line.trim().isEmpty()) continue;

                String[] parts = line.split(";");
                String code = parts[0];
                String name = parts[1];
                String catStr = parts[2];
                int qty = Integer.parseInt(parts[3]);
                String expected = parts[4];

                try {
                    Category cat = Category.valueOf(catStr);
                    StockItem item = new StockItem(code, name, cat, qty);
                    wh.addItem(item);
                    System.out.println("OK: добавлен " + code);
                    successCount++;
                } catch (Exception e) {
                    System.out.println("SKIP: " + code + " (Ошибка: " + e.getMessage() + ")");
                    skipCount++;
                }
            }
            System.out.println("Итог: Успешно = " + successCount + ", Пропущено = " + skipCount);
        } catch (IOException e) {
            System.out.println("Ошибка чтения файла: " + e.getMessage());
        }
    }

    // ИНТЕРАКТИВНЫЙ РЕЖИМ (Для защиты)
    private static void runInteractive() {
        System.out.println("--- Интерактивный режим (введите 'help' для списка команд) ---");
        Warehouse wh = new Warehouse();
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.print("> ");
            String input = scanner.nextLine();
            if (input.trim().isEmpty()) continue;

            String[] parts = input.split(" ");
            String command = parts[0].toLowerCase();

            try {
                if (command.equals("exit")) {
                    System.out.println("Выход...");
                    break;
                } else if (command.equals("add")) {
                    Category cat = Category.valueOf(parts[3]);
                    StockItem item = new StockItem(parts[1], parts[2], cat, Integer.parseInt(parts[4]));
                    wh.addItem(item);
                    System.out.println("Товар добавлен.");
                } else if (command.equals("receive")) {
                    wh.receive(parts[1], Integer.parseInt(parts[2]));
                    System.out.println("Приход выполнен.");
                } else if (command.equals("issue")) {
                    wh.issue(parts[1], Integer.parseInt(parts[2]));
                    System.out.println("Выдача выполнена.");
                } else if (command.equals("find")) {
                    Category cat = Category.valueOf(parts[1]);
                    List<StockItem> found = wh.findByCategory(cat);
                    System.out.println("Найдено позиций: " + found.size());
                    for (StockItem item : found) {
                        System.out.println(item.getCode() + " - " + item.getQuantity() + " шт.");
                    }
                } else if (command.equals("totals")) {
                    Map<Category, Integer> totals = wh.totalsByCategory();
                    for (Map.Entry<Category, Integer> entry : totals.entrySet()) {
                        System.out.println(entry.getKey() + ": " + entry.getValue() + " шт.");
                    }
                } else if (command.equals("empty")) {
                    List<StockItem> almostEmpty = wh.addAlmostEmptyItems();
                    System.out.println("Почти пустые (остаток 1): " + almostEmpty.size());
                    for (StockItem item : almostEmpty) {
                        System.out.println(item.getCode());
                    }
                } else {
                    System.out.println("Неизвестная команда. Доступно: add, receive, issue, find, totals, empty, exit");
                }
            } catch (Exception e) {
                System.out.println("ОШИБКА: " + e.getMessage());
            }
        }
        scanner.close();
    }

    private static void check(boolean condition) {
        if (!condition) {
            throw new RuntimeException();
        }
    }
}