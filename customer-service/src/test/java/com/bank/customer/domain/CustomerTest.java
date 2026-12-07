package com.bank.customer.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CustomerTest {
    @Test
    void updatesPersonalDetailsAndCanBeDeactivated() {
        var customer = new Customer("Jose Lema", "Masculino", 30, "TEST-01",
            "Otavalo sn y principal", "098254785", "test-hash", true);

        assertThat(customer.isActive()).isTrue();

        customer.update("Jose Lema", "Masculino", 30, "TEST-01",
            "Nueva dirección", "098254785", "test-hash", false);

        assertThat(customer.isActive()).isFalse();
        assertThat(customer.getAddress()).isEqualTo("Nueva dirección");
        assertThat(customer.getIdentification()).isEqualTo("TEST-01");
        assertThat(customer.getPhone()).isEqualTo("098254785");
    }
}
