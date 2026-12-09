package com.algaworks.algashop.ordering.domain.model.entity;

import com.algaworks.algashop.ordering.domain.model.exception.OrderCannotBeEditedException;
import com.algaworks.algashop.ordering.domain.model.valueobject.Billing;
import com.algaworks.algashop.ordering.domain.model.valueobject.Product;
import com.algaworks.algashop.ordering.domain.model.valueobject.Quantity;
import com.algaworks.algashop.ordering.domain.model.valueobject.Shipping;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Arrays;
import java.util.stream.Stream;

public class OrderChangingTest {
    private static Stream<Arguments> invalidStatuses() {
        var forbiddenStatues = Arrays.stream(OrderStatus.values()).filter(s -> !OrderStatus.DRAFT.equals(s));
        return forbiddenStatues.map(Arguments::of);
    }

    @ParameterizedTest
    @MethodSource("invalidStatuses")
    public void given_order_not_draft_when_try_change_billing_should_not_allow(OrderStatus orderStatus) {
        Order order =
                OrderTestDataBuilder.anOrder().status(orderStatus).build();
        Billing billing = OrderTestDataBuilder.aBilling();
        Assertions.assertThatExceptionOfType(OrderCannotBeEditedException.class)
                .isThrownBy(() -> order.changeBilling(billing));
    }

    @ParameterizedTest
    @MethodSource("invalidStatuses")
    public void given_order_not_draft_when_try_change_shipping_should_not_allow(OrderStatus orderStatus) {
        Order order =
                OrderTestDataBuilder.anOrder().status(orderStatus).build();
        Shipping shipping = OrderTestDataBuilder.aShipping();
        Assertions.assertThatExceptionOfType(OrderCannotBeEditedException.class)
                .isThrownBy(() -> order.changeShipping(shipping));
    }


    @ParameterizedTest
    @MethodSource("invalidStatuses")
    public void given_order_not_draft_when_try_add_item_should_not_allow(OrderStatus orderStatus) {
        Order order =
                OrderTestDataBuilder.anOrder().status(orderStatus).build();
        Product product = ProductTestDataBuilder.aProduct().build();
        Quantity quantity = new Quantity(1);

        Assertions.assertThatExceptionOfType(OrderCannotBeEditedException.class)
                .isThrownBy(() -> order.addItem(product, quantity));
    }

    @ParameterizedTest
    @MethodSource("invalidStatuses")
    public void given_order_not_draft_when_try_change_item_quantity_should_not_allow(OrderStatus orderStatus) {
        Order order =
                OrderTestDataBuilder.anOrder().status(orderStatus).build();
        OrderItem orderItem = order.items().iterator().next();
        Quantity quantity = new Quantity(10);


        Assertions.assertThatThrownBy(
                        () -> order.changeItemQuantity(orderItem.id(), quantity))
                .isInstanceOf(OrderCannotBeEditedException.class);
    }
}
