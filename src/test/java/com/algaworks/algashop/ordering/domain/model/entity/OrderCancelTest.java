package com.algaworks.algashop.ordering.domain.model.entity;

import com.algaworks.algashop.ordering.domain.model.exception.OrderStatusCannotBeChangedException;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.stream.Stream;

public class OrderCancelTest {

    private static Stream<Arguments> validStatuses() {
        var forbiddenStatues = Arrays.stream(OrderStatus.values()).filter(s -> !OrderStatus.CANCELED.equals(s));
        return forbiddenStatues.map(Arguments::of);
    }


    // Pedido em status DRAFT, PLACED, PAID ou READY:
    // Deve permitir o cancelamento com sucesso.
    // O status do pedido deve ser atualizado para CANCELED.
    // A propriedade canceledAt deve estar preenchida com a data/hora atual.

    @ParameterizedTest()
    @MethodSource("validStatuses")
    public void given_not_canceled_order_when_changing_to_canceled_should_allow(OrderStatus status) {
        var order = OrderTestDataBuilder.anOrder().status(status).build();
        order.cancel();

        Assertions.assertWith(order,

                o -> Assertions.assertThat(o.status()).isEqualTo(OrderStatus.CANCELED),
                o -> Assertions.assertThat(o.isCanceled()).isTrue(),
                o -> Assertions.assertThat(o.canceledAt()).isBetween(
                        OffsetDateTime.now().minusSeconds(10),
                        OffsetDateTime.now().plusSeconds(10)
                ));
    }


    // Pedido já em status CANCELED:
    // A tentativa de cancelamento deve resultar em exceção.
    // O status do pedido deve permanecer inalterado.
    // A propriedade canceledAt não deve ser modificada.
    @Test
    public void given_canceled_order_when_changing_to_canceled_should_not_allow() {
        var order = OrderTestDataBuilder.anOrder().status(OrderStatus.CANCELED).build();
        var canceledAt = order.canceledAt();

        Assertions.assertThatExceptionOfType(OrderStatusCannotBeChangedException.class)
                .isThrownBy(order::cancel);

        Assertions.assertWith(order,
                o -> Assertions.assertThat(o.status()).isEqualTo(OrderStatus.CANCELED),
                o -> Assertions.assertThat(o.canceledAt()).isEqualTo(canceledAt));
    }


}
