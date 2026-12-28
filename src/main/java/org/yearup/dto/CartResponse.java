package org.yearup.dto;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

public class CartResponse {
    private Map<Integer, CartLine> items = new HashMap<>();

    public Map<Integer, CartLine> getItems() {
        return items;
    }

    public void setItems(Map<Integer, CartLine> items) {
        this.items = items;
    }

    public boolean contains(int productId) {
        return items.containsKey(productId);
    }

    public void add(CartLine item) {
        items.put(item.getProductId(), item);
    }

    public CartLine get(int productId) {
        return items.get(productId);
    }

    public BigDecimal getTotal() {
        BigDecimal total = items.values()
                .stream()
                .map(CartLine::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return total;
    }

}
