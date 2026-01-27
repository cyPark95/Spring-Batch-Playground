package pcy.study.skeleton.job.dormant;

import lombok.RequiredArgsConstructor;
import pcy.study.skeleton.core.batch.ItemWriter;
import pcy.study.skeleton.domain.customer.Customer;
import pcy.study.skeleton.domain.email.EmailProvider;

@RequiredArgsConstructor
public class PreviousDormantBatchItemWriter implements ItemWriter<Customer> {

    private final EmailProvider emailProvider;

    @Override
    public void write(Customer customer) {
        emailProvider.send(customer.getEmail(), "휴면 계정 전환 대상 안내", "1주일 후 휴면 계정으로 전환 될 예정입니다.");
    }
}
