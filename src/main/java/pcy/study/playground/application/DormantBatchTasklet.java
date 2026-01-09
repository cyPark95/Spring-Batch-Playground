package pcy.study.playground.application;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import pcy.study.playground.batch.TaskLet;
import pcy.study.playground.customer.Customer;
import pcy.study.playground.customer.CustomerRepository;
import pcy.study.playground.email.EmailProvider;

@Component
@RequiredArgsConstructor
public class DormantBatchTasklet implements TaskLet {

    private final CustomerRepository customerRepository;
    private final EmailProvider emailProvider;

    @Override
    public void execute() {
        int pageNo = 0;

        while (true) {
            // 1. 사용자를 조회한다.
            PageRequest pageRequest = PageRequest.of(pageNo++, 1, Sort.by("id").ascending());
            Page<Customer> page = customerRepository.findAll(pageRequest);

            if (page.isEmpty()) {
                break;
            }

            Customer customer = page.getContent().getFirst();

            // 2. 휴면 계정 대상을 추출 및 변환한다.
            if (!customer.isDormant()) {
                continue;
            }

            customer.changeDormant();

            // 3. 휴면 계정으로 상태를 변경한다.
            customerRepository.save(customer);

            // 4. 메일을 전송한다.
            emailProvider.send(customer.getEmail(), "휴면 전환 안내 이메일립니다.", "내용");
        }
    }
}
