package ru.edu.pr06;

import java.util.Objects;

public class StockItem {
    private final String code;
    private final String name;
    private final Category category;
    private int quantity;

    public StockItem(String code, String name, Category category, int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException();
        }
        this.code = code;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
    }

    public void increase(int q) {
        if (q <= 0) {
            throw new IllegalArgumentException();
        }
        this.quantity += q;
    }

    public void decrease(int q) {
        if (q <= 0 || this.quantity - q < 1) {
            throw new IllegalArgumentException();
        }
        this.quantity -= q;
    }

    public String getCode() {
        return code;
    }

    public Category getCategory() {
        return category;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        StockItem stockItem = (StockItem) o;
        return Objects.equals(code, stockItem.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }
}