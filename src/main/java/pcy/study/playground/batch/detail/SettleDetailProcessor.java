package pcy.study.playground.batch.detail;

import lombok.NonNull;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.StepExecutionListener;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import pcy.study.playground.domain.ServicePolicy;
import pcy.study.playground.domain.SettleDetail;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
public class SettleDetailProcessor implements ItemProcessor<KeyAndCount, SettleDetail>, StepExecutionListener {

    private final DateTimeFormatter dateTimeFormatter =  DateTimeFormatter.ofPattern("yyyyMMdd");

    private StepExecution stepExecution;

    @Nullable
    @Override
    public SettleDetail process(@NonNull KeyAndCount item) throws Exception {
        Key key = item.key();
        ServicePolicy servicePolicy = ServicePolicy.findById(key.serviceId());
        Long count = item.count();
        String targetDate = stepExecution.getJobParameters().getString("targetDate");

        return new SettleDetail(
                key.customerId(),
                key.serviceId(),
                count,
                servicePolicy.getFee() * count,
                LocalDate.parse(targetDate, dateTimeFormatter)
        );
    }

    @Override
    public void beforeStep(StepExecution stepExecution) {
        this.stepExecution = stepExecution;
    }
}
