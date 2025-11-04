package com.smgame.server;

import com.smgame.common.Models.*;
import java.util.*;

public class ScoreEngine {
// +1 điểm nếu đúng sản phẩm, đúng số lượng và đúng thứ tự (theo index trong order)

    public static RoundResult score(Order order, SubmitPayload sub) {
        RoundResult rr = new RoundResult();
        rr.orderId = order.orderId;
        rr.max = order.items.size();
        rr.total = 0;
        List<ScoreEntry> entries = new ArrayList<>();
        for (int i = 0; i < order.items.size(); i++) {
            OrderItem oi = order.items.get(i);
            boolean ok = false;
            if (sub != null && i < sub.lines.size()) {
                SubmitLine sl = sub.lines.get(i);
                ok = sl.productId != null && sl.productId.equals(oi.productId) && sl.quantity == oi.quantity;
            }
            ScoreEntry se = new ScoreEntry();
            se.productId = oi.productId;
            se.correct = ok;
            entries.add(se);
            if (ok) {
                rr.total++;
            }
        }
        rr.entries = entries;
        return rr;
    }
}
