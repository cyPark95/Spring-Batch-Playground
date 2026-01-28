package pcy.study.playground.batch.group;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pcy.study.playground.domain.Customer;
import pcy.study.playground.domain.repository.FakeCustomerRepository;

import static org.assertj.core.api.Assertions.assertThat;

class SettleGroupReaderTest {

    private SettleGroupReader reader;

    @BeforeEach
    void setUp() {
        FakeCustomerRepository customerRepository = new FakeCustomerRepository();
        reader = new SettleGroupReader(customerRepository);
    }

    @DisplayName("20명의 고객 데이터를 모두 읽고 나면 null을 반환한다.")
    @Test
    void read_readsAll20CustomersAndThenReturnsNull() throws Exception {
        // when
        // then
        for (int i = 0; i < 20; i++) {
            Customer customer = reader.read();
            assertThat(customer).isNotNull();
            assertThat(customer.getId()).isEqualTo(i);
        }

        Customer customer = reader.read();
        assertThat(customer).isNull();
    }
}
