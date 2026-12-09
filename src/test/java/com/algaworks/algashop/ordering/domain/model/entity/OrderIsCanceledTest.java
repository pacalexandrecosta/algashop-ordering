package com.algaworks.algashop.ordering.domain.model.entity;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Arrays;
import java.util.stream.Stream;

public class OrderIsCanceledTest {

    private static Stream<Arguments> validStatuses() {
        var forbiddenStatues = Arrays.stream(OrderStatus.values()).filter(s -> !OrderStatus.CANCELED.equals(s));
        return forbiddenStatues.map(Arguments::of);
    }


    // Verificação com isCanceled():
    // Deve retornar true apenas se o status atual for CANCELED.
    // Deve retornar false em qualquer outro status.
    @ParameterizedTest()
    @MethodSource("validStatuses")
    public void given_not_canceled_order_is_canceled_should_be_false(OrderStatus status) {
        var order = OrderTestDataBuilder.anOrder().status(status).build();
        Assertions.assertThat(order.isCanceled()).isFalse();
        Assertions.assertThat(order.canceledAt()).isNull();
    }

    @Test
    public void given_canceled_is_canceled_should_be_true() {
        var order = OrderTestDataBuilder.anOrder().status(OrderStatus.CANCELED).build();
        Assertions.assertThat(order.isCanceled()).isTrue();
    }


}
