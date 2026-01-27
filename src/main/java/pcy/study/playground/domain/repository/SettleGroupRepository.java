package pcy.study.playground.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pcy.study.playground.domain.SettleGroup;

import java.time.LocalDate;
import java.util.List;

public interface SettleGroupRepository extends JpaRepository<SettleGroup, Long> {

    @Query(value = """
            SELECT new SettleGroup(detail.customerId, detail.serviceId, SUM(detail.count), SUM(detail.fee))
            FROM SettleDetail detail
            WHERE detail.targetDate BETWEEN :start AND :end
            AND detail.customerId = :customerId
            GROUP BY detail.customerId, detail.serviceId
            """)
    List<SettleGroup> findGroupByCustomerIdAndServiceId(LocalDate start, LocalDate end, Long customerId);
}
