package pcy.study.playground.skeleton.job.dormant;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import pcy.study.playground.skeleton.core.batch.ItemReader;
import pcy.study.playground.skeleton.domain.customer.Customer;
import pcy.study.playground.skeleton.domain.customer.CustomerRepository;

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
