package pcy.study.playground.domain.repository;

import org.springframework.data.domain.Pageable;
import pcy.study.playground.domain.Customer;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository {

    List<Customer> findAll(Pageable pageable);

    Optional<Customer> findById(Long id);
}
