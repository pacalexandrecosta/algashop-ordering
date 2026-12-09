package com.algaworks.algashop.ordering.domain.model.entity;

import com.algaworks.algashop.ordering.domain.model.exception.OrderCannotBeEditedException;
import com.algaworks.algashop.ordering.domain.model.exception.OrderDoesNotContainOrderItemException;
import com.algaworks.algashop.ordering.domain.model.valueobject.id.OrderItemId;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Arrays;
import java.util.stream.Stream;

public class OrderRemoveItemTest {
    private static Stream<Arguments> invalidStatuses() {
        var forbiddenStatues = Arrays.stream(OrderStatus.values()).filter(s -> !OrderStatus.DRAFT.equals(s));
        return forbiddenStatues.map(Arguments::of);
    }

    // Remoção de item com sucesso:
    //
    //Pedido em estado DRAFT, com dois itens.
    //Remoção de um item.
    //Verificação de totais e quantidade de itens após a remoção.
    @Test
    public void given_order_draft_when_removing_items_should_allow_change() throws Exception {
        var order = OrderTestDataBuilder.anOrder().withItems(true).build();
        var previousAmount = order.totalAmount();
        var previousQuantity = order.totalItems();

        var orderItem = order.items().iterator().next();
        var amountRemoved = orderItem.totalAmount();
        var quantityRemoved = orderItem.quantity();

        Assertions.assertThatNoException().isThrownBy(() -> order.removeItem(orderItem.id()));

        var currentAmount = order.totalAmount();
        var currentQuantity = order.totalItems();

        var diffAmount = previousAmount.subtract(currentAmount);
        Assertions.assertThat(diffAmount).isEqualTo(amountRemoved);

        var diffQuantity = previousQuantity.value() - currentQuantity.value();
        Assertions.assertThat(diffQuantity).isEqualTo(quantityRemoved.value());
    }


    // Remoção de item inexistente:
    //
    // Pedido em estado DRAFT.
    // Tentativa de remover um item que não está presente.
    // Verificação do lançamento da exceção OrderDoesNotContainOrderItemException.
    @Test
    public void given_order_draft_when_removing_inexistent_items_should_now_allow() throws Exception {
        var order = OrderTestDataBuilder.anOrder().withItems(true).build();
        var previousAmount = order.totalAmount();
        var previousQuantity = order.totalItems();

        Assertions.assertThatExceptionOfType(OrderDoesNotContainOrderItemException.class)
                .isThrownBy(() -> order.removeItem(new OrderItemId()));

        var currentAmount = order.totalAmount();
        var currentQuantity = order.totalItems();

        Assertions.assertThat(currentAmount).isEqualTo(previousAmount);
        Assertions.assertThat(currentQuantity).isEqualTo(previousQuantity);

    }


    // Tentativa de remoção em pedido não editável:
    //
    // Pedido em estado PLACED.
    // Tentativa de remoção de item.
    // Verificação do lançamento da exceção OrderCannotBeEditedException.
    @ParameterizedTest
    @MethodSource("invalidStatuses")
    public void given_order_not_draft_when_removing_existent_items_should_not_allow(OrderStatus orderStatus) throws Exception {
        Order order =
                OrderTestDataBuilder.anOrder().status(orderStatus).withItems(true).build();
        var previousAmount = order.totalAmount();
        var previousQuantity = order.totalItems();

        var orderItem = order.items().iterator().next();
        Assertions.assertThatExceptionOfType(OrderCannotBeEditedException.class)
                .isThrownBy(() -> order.removeItem(orderItem.id()));

        var currentAmount = order.totalAmount();
        var currentQuantity = order.totalItems();

        Assertions.assertThat(currentAmount).isEqualTo(previousAmount);
        Assertions.assertThat(currentQuantity).isEqualTo(previousQuantity);

    }
}
