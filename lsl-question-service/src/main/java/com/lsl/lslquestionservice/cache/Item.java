package com.lsl.lslquestionservice.cache;

import java.util.Objects;

public final class Item {
    private final String key;
    private final int count;

    public Item(String key, int count) {
        this.key = key;
        this.count = count;
    }

    public String key() {
        return key;
    }

    public int count() {
        return count;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (Item) obj;
        return Objects.equals(this.key, that.key) &&
                this.count == that.count;
    }

    @Override
    public int hashCode() {
        return Objects.hash(key, count);
    }

    @Override
    public String toString() {
        return "Item[" +
                "key=" + key + ", " +
                "count=" + count + ']';
    }
}