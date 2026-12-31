package com.peaffee.repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.peaffee.dto.order.OrderItemRequest;
import com.peaffee.entity.Order;
import com.peaffee.exception.ApiException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Private, temporary cart bindings. The PayPal order id is public to PayPal and is not the checkout key. */
@Repository
public class PaypalCheckoutRepository {
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;

    public PaypalCheckoutRepository(JdbcTemplate jdbc, ObjectMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    public record Line(long productId, String slug, int quantity, int unitPriceCents) {}
    public record Cart(List<Line> lines, String promoCode) {
        public static Cart from(Order order) {
            return new Cart(order.getItems().stream()
                    .map(i -> new Line(i.getProductId(), i.getSlug(), i.getQuantity(), i.getUnitPriceCents())).toList(),
                    order.getPromoCode());
        }

        public List<OrderItemRequest> items() {
            return lines.stream().map(i -> new OrderItemRequest(i.slug(), i.quantity())).toList();
        }
    }
    public record Checkout(UUID key, String orderNo, String paypalId, Long userId,
                           Cart cart, int totalCents, boolean requiresShipping) {}

    @Transactional
    public UUID save(Order quote, String paypalId) {
        UUID key = UUID.randomUUID();
        jdbc.update("delete from paypal_checkouts where expires_at <= now()");
        try {
            jdbc.update("""
                    insert into paypal_checkouts(checkout_key, order_no, paypal_order_id, user_id,
                                                 cart_json, total_cents, requires_shipping)
                    values (?, ?, ?, ?, ?, ?, ?)
                    """, key, quote.getOrderNo(), paypalId, quote.getUserId(), json.writeValueAsString(Cart.from(quote)),
                    quote.getTotalCents(), quote.isRequiresShipping());
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not serialize PayPal cart", e);
        }
        return key;
    }

    public Checkout get(UUID key, String paypalId, Long userId, boolean lock) {
        String sql = "select * from paypal_checkouts where checkout_key = ? and paypal_order_id = ?"
                + " and expires_at > now()" + (lock ? " for update" : "");
        return jdbc.query(sql, (rs, n) -> {
            try {
                return new Checkout(key, rs.getString("order_no"), paypalId, rs.getObject("user_id", Long.class),
                        json.readValue(rs.getString("cart_json"), Cart.class), rs.getInt("total_cents"),
                        rs.getBoolean("requires_shipping"));
            } catch (JsonProcessingException e) {
                throw new IllegalStateException("Invalid PayPal cart", e);
            }
        }, key, paypalId).stream().filter(c -> Objects.equals(c.userId(), userId)).findFirst()
                .orElseThrow(() -> ApiException.notFound("Checkout not found or expired"));
    }
}
