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

public class OrderMarkAsReadyTest {

    private static Stream<Arguments> invalidStatuses() {
        var forbiddenStatues = Arrays.stream(OrderStatus.values()).filter(s -> !OrderStatus.PAID.equals(s));
        return forbiddenStatues.map(Arguments::of);
    }


    // Pedido com status PAID:
    // Ao chamar markAsReady(), o pedido deve passar para o status READY.
    // A propriedade readyAt deve ser preenchida com a data/hora atual.
    @Test
    public void given_paid_order_when_changing_to_ready_should_allow() {
        var order = OrderTestDataBuilder.anOrder().status(OrderStatus.PAID).build();
        order.markAsReady();

        Assertions.assertWith(order,

                o -> Assertions.assertThat(o.status()).isEqualTo(OrderStatus.READY),
                o -> Assertions.assertThat(o.readyAt()).isBetween(
                        OffsetDateTime.now().minusSeconds(10),
                        OffsetDateTime.now().plusSeconds(10)
                ));
    }


    // Pedido com status diferente de PAID:
    // Tentativas de invocar markAsReady() devem resultar em exceção.
    // O status do pedido não deve ser alterado.
    // A propriedade readyAt deve permanecer nula.
    @ParameterizedTest()
    @MethodSource("invalidStatuses")
    public void given_not_paid_order_when_changing_to_ready_should_not_allow(OrderStatus status) {
        var order = OrderTestDataBuilder.anOrder().status(status).build();
        var readyAt = order.readyAt();

        Assertions.assertThatExceptionOfType(OrderStatusCannotBeChangedException.class)
                .isThrownBy(order::markAsReady);

        Assertions.assertWith(order,
                o -> Assertions.assertThat(o.status()).isEqualTo(status),
                o -> Assertions.assertThat(o.readyAt()).isEqualTo(readyAt));
    }

}
