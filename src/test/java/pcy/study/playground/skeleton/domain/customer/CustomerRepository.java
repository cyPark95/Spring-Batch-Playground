package pcy.study.playground.skeleton.domain.customer;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    int countCustomerByStatus(Customer.Status status);
}
