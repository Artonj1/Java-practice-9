package ru.edu.pr06;

import java.util.*;

public class Warehouse {
    private final Map<String, StockItem> items = new HashMap<>();
    private final List<StockMovement> movements = new ArrayList<>();

    public void addItem(StockItem item) {
        if (item == null) {
            throw new IllegalArgumentException();
        }
        if (items.containsKey(item.getCode())) {
            throw new IllegalArgumentException();
        }
        items.put(item.getCode(), item);
    }

    public void receive(String code, int q) {
        StockItem item = items.get(code);
        if (item == null) {
            throw new IllegalArgumentException();
        }
        item.increase(q);
        movements.add(new StockMovement(code, MovementType.RECEIVE, q));
    }

    public void issue(String code, int q) {
        StockItem item = items.get(code);
        if (item == null) {
            throw new IllegalArgumentException();
        }
        item.decrease(q);
        movements.add(new StockMovement(code, MovementType.ISSUE, q));
    }

    public List<StockItem> findByCategory(Category c) {
        List<StockItem> result = new ArrayList<>();
        for (StockItem item : items.values()) {
            if (item.getCategory() == c) {
                result.add(item);
            }
        }
        return result;
    }

    public Map<Category, Integer> totalsByCategory() {
        Map<Category, Integer> totals = new HashMap<>();
        for (StockItem item : items.values()) {
            Category cat = item.getCategory();
            totals.put(cat, totals.getOrDefault(cat, 0) + item.getQuantity());
        }
        return totals;
    }

    public List<StockItem> addAlmostEmptyItems() {
        List<StockItem> almostEmpty = new ArrayList<>();
        for (StockItem item : items.values()) {
            if (item.getQuantity() == 1) {
                almostEmpty.add(item);
            }
        }
        return almostEmpty;
    }

    public int itemsCount() {
        return items.size();
    }

    public int movementsCount() {
        return movements.size();
    }
}