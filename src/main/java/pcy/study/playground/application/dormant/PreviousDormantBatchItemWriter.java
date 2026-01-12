package pcy.study.playground.application.dormant;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pcy.study.playground.batch.ItemWriter;
import pcy.study.playground.customer.Customer;
import pcy.study.playground.email.EmailProvider;

@Component
@RequiredArgsConstructor
public class PreviousDormantBatchItemWriter implements ItemWriter<Customer> {

    private final EmailProvider emailProvider;

    @Override
    public void write(Customer customer) {
        emailProvider.send(customer.getEmail(), "휴면 계정 전환 대상 안내", "1주일 후 휴면 계정으로 전환 될 예정입니다.");
    }
}
