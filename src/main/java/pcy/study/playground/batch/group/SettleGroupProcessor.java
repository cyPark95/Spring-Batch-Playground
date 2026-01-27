package pcy.study.playground.batch.group;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.StepExecutionListener;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import pcy.study.playground.domain.Customer;
import pcy.study.playground.domain.SettleGroup;
import pcy.study.playground.domain.repository.SettleGroupRepository;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
@RequiredArgsConstructor
public class SettleGroupProcessor implements ItemProcessor<Customer, List<SettleGroup>>, StepExecutionListener {

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final SettleGroupRepository settleGroupRepository;

    private StepExecution stepExecution;

    @Nullable
    @Override
    public List<SettleGroup> process(@NonNull Customer item) throws Exception {
        String targetDate = stepExecution.getJobParameters().getString("targetDate");
        LocalDate end = LocalDate.parse(targetDate, formatter);

        return settleGroupRepository.findGroupByCustomerIdAndServiceId(
                end.minusDays(6),
                end,
                item.getId()
        );
    }

    @Override
    public void beforeStep(StepExecution stepExecution) {
        this.stepExecution = stepExecution;
    }
}
