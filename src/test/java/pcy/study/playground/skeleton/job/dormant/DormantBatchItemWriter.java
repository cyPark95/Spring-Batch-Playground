package pcy.study.playground.skeleton.job.dormant;

import lombok.RequiredArgsConstructor;
import pcy.study.playground.skeleton.core.batch.ItemWriter;
import pcy.study.playground.skeleton.domain.customer.Customer;
import pcy.study.playground.skeleton.domain.customer.CustomerRepository;
import pcy.study.playground.skeleton.domain.email.EmailProvider;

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
