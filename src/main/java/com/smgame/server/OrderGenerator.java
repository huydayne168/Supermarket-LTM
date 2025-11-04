package com.smgame.server;

import com.smgame.common.Models.*;
import java.util.*;

public class OrderGenerator {

    static final Random R = new Random();

// Pool sản phẩm demo (thay bằng file/DB ngoài thực tế)
    static final List<Product> PRODUCTS = List.of(
            prod("p_cola", "Coca Cola", Category.DRINK),
            prod("p_pepsi", "Pepsi", Category.DRINK),
            prod("p_milk", "Fresh Milk", Category.DRINK),
            prod("p_apple", "Apple", Category.FOOD),
            prod("p_banana", "Banana", Category.FOOD),
            prod("p_pan", "Frying Pan", Category.HOME),
            prod("p_soap", "Dish Soap", Category.HOME)
    );

    private static Product prod(String id, String name, Category c) {
        Product p = new Product();
        p.id = id;
        p.name = name;
        p.category = c;
        p.image = "";
        return p;
    }

    public static Order randomOrder() {
        Order o = new Order();
        o.orderId = "O" + UUID.randomUUID().toString().substring(0, 8);
        int n = 3 + R.nextInt(3); // 3..5 items
        List<Product> shuffled = new ArrayList<>(PRODUCTS);
        Collections.shuffle(shuffled, R);
        for (int i = 0; i < n; i++) {
            Product p = shuffled.get(i);
            OrderItem it = new OrderItem();
            it.productId = p.id;
            it.quantity = 1 + R.nextInt(3);
            o.items.add(it);
        }
        return o;
    }
}
