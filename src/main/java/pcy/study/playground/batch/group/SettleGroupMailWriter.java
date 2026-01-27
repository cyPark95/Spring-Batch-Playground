package pcy.study.playground.batch.group;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.stereotype.Component;
import pcy.study.playground.batch.support.EmailProvider;
import pcy.study.playground.domain.Customer;
import pcy.study.playground.domain.ServicePolicy;
import pcy.study.playground.domain.SettleGroup;
import pcy.study.playground.domain.repository.CustomerRepository;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class SettleGroupMailWriter implements ItemWriter<List<SettleGroup>> {

    private final CustomerRepository customerRepository;
    private final EmailProvider emailProvider;

    @Override
    public void write(@NonNull Chunk<? extends List<SettleGroup>> chunk) throws Exception {
        for (List<SettleGroup> settleGroups : chunk) {
            if (settleGroups.isEmpty()) {
                continue;
            }

            Long customerId = settleGroups.getFirst().getCustomerId();
            Customer customer = customerRepository.findById(customerId).orElseThrow();

            Long totalCount = settleGroups.stream()
                    .map(SettleGroup::getTotalCount)
                    .reduce(0L, Long::sum);

            Long totalFee = settleGroups.stream()
                    .map(SettleGroup::getTotalFee)
                    .reduce(0L, Long::sum);

            String serviceDetails = settleGroups.stream()
                    .map(it -> "\"%s\" - 총 사용수 : %s, 총 비용 : %s".formatted(
                            ServicePolicy.findById(it.getServiceId()).getUrl(),
                            it.getTotalCount(),
                            it.getTotalFee()
                    )).collect(Collectors.joining("\n"));

            String mailMessage = """
                    안녕하세요. %s 고객님.
                    사용하신 유료 API 과금 안내드립니다.
                    총 %s 건을 사용하셨으며, %s 원의 비용이 발생했습니다.
                    세부내역은 다음과 같습니다.
                    
                    %s
                    
                    감사합니다.
                    """.formatted(customer.getName(), totalCount, totalFee, serviceDetails);

            emailProvider.send(customer.getEmail(), "유료 API 과금 안내", mailMessage);
        }
    }
}
