package pcy.study.playground.application.dormant;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pcy.study.playground.batch.ItemWriter;
import pcy.study.playground.customer.Customer;
import pcy.study.playground.customer.CustomerRepository;
import pcy.study.playground.email.EmailProvider;

@Component
@RequiredArgsConstructor
public class DormantBatchItemWriter implements ItemWriter<Customer> {

    private final CustomerRepository customerRepository;
    private final EmailProvider emailProvider;

    @Override
    public void write(Customer customer) {
        customerRepository.save(customer);
        emailProvider.send(customer.getEmail(), "휴면 전환 안내 이메일입니다.", "내용");
    }
}
