package pcy.study.playground.application.dormant;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import pcy.study.playground.batch.ItemReader;
import pcy.study.playground.customer.Customer;
import pcy.study.playground.customer.CustomerRepository;

@Component
@RequiredArgsConstructor
public class AllCustomerItemReader implements ItemReader<Customer> {

    private final CustomerRepository customerRepository;

    private int pageNo = 0;

    @Override
    public Customer read() {
        PageRequest pageRequest = PageRequest.of(pageNo++, 1, Sort.by("id").ascending());
        Page<Customer> page = customerRepository.findAll(pageRequest);

        if (page.isEmpty()) {
            pageNo = 0;
            return null;
        }

        return page.getContent().getFirst();
    }
}
