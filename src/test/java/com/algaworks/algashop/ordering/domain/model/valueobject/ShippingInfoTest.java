package com.algaworks.algashop.ordering.domain.model.valueobject;


import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

class ShippingInfoTest {

    Money validMoney = new Money("100");
    LocalDate validExpectedDate = LocalDate.now();
    Recipient validRecipient = Recipient
            .builder()
            .phone(new Phone(("111")))
            .document(new Document("111"))
            .fullName(new FullName("John", "Doe"))
            .build();

    Address validAddress = Address.builder()
            .street("Bourbon Street")
            .number("Anonymized")
            .neighborhood("North Ville")
            .city("York")
            .state("South California")
            .zipCode(new ZipCode("12345"))
            .complement(null)
            .build();

    @Test
    @DisplayName("Should reject null cost")
    void given_null_cost_when_creating_should_throw_exception() {
        Assertions
                .assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new Shipping(null, validExpectedDate, validRecipient, validAddress));
    }

    @Test
    @DisplayName("Should reject null expected date")
    void given_null_expectedDate_when_creating_should_throw_exception() {
        Assertions
                .assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new Shipping(validMoney, null, validRecipient, validAddress));
    }

    @Test
    @DisplayName("Should reject null recipient")
    void given_null_recipient_when_creating_should_throw_exception() {
        Assertions
                .assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new Shipping(validMoney, validExpectedDate, null, validAddress));
    }

    @Test
    @DisplayName("Should reject null address")
    void given_null_address_when_creating_should_throw_exception() {
        Assertions
                .assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new Shipping(validMoney, validExpectedDate, validRecipient, null));
    }

}