package pcy.study.playground.domain.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import pcy.study.playground.domain.SettleDetail;
import pcy.study.playground.domain.SettleGroup;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class SettleGroupRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private SettleGroupRepository settleGroupRepository;

    @DisplayName("특정 고객과 기간으로 조회 시 SettleDetail을 그룹화하고 합산하여 SettleGroup 리스트를 반환한다.")
    @Test
    void findGroupByCustomerIdAndServiceId() {
        // given
        LocalDate targetDate = LocalDate.of(2024, 5, 7);

        long customerId = 1L;
        entityManager.persist(new SettleDetail(customerId, 100L, 5L, 500L, targetDate));
        entityManager.persist(new SettleDetail(customerId, 100L, 3L, 300L, targetDate));
        entityManager.persist(new SettleDetail(customerId, 200L, 2L, 220L, targetDate));
        entityManager.persist(new SettleDetail(customerId, 100L, 10L, 1000L, targetDate.minusDays(1)));

        entityManager.persist(new SettleDetail(-1L, 100L, 4L, 400L, targetDate));

        entityManager.flush();
        entityManager.clear();

        // when
        LocalDate startDate = targetDate;
        LocalDate endDate = targetDate;
        List<SettleGroup> result = settleGroupRepository.findGroupByCustomerIdAndServiceId(startDate, endDate, customerId);

        // then
        assertThat(result).hasSize(2);

        // 고객 1, 100 서비스 결과 검증
        SettleGroup serviceA = result.stream()
                .filter(it -> it.getServiceId() == 100)
                .findFirst()
                .orElseThrow();
        assertThat(serviceA.getCustomerId()).isEqualTo(customerId);
        assertThat(serviceA.getTotalCount()).isEqualTo(5 + 3);
        assertThat(serviceA.getTotalFee()).isEqualTo(500 + 300);

        // 고객 1, 200 서비스 결과 검증
        SettleGroup serviceB = result.stream()
                .filter(it -> it.getServiceId() == 200)
                .findFirst()
                .orElseThrow();
        assertThat(serviceB.getCustomerId()).isEqualTo(customerId);
        assertThat(serviceB.getTotalCount()).isEqualTo(2);
        assertThat(serviceB.getTotalFee()).isEqualTo(220);
    }

    @DisplayName("조회 기간 내에 데이터가 없는 경우 빈 리스트를 반환한다.")
    @Test
    void findGroupByCustomerIdAndServiceId_returnsEmptyListWhenNoData() {
        // given
        LocalDate startDate = LocalDate.of(2024, 5, 1);
        LocalDate endDate = LocalDate.of(2024, 5, 31);

        // when
        List<SettleGroup> result = settleGroupRepository.findGroupByCustomerIdAndServiceId(startDate, endDate, -1L);

        // then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
    }
}
