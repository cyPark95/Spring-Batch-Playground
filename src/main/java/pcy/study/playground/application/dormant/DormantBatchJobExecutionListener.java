package pcy.study.playground.application.dormant;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pcy.study.playground.batch.JobExecution;
import pcy.study.playground.batch.JobExecutionListener;
import pcy.study.playground.email.EmailProvider;

@Component
@RequiredArgsConstructor
public class DormantBatchJobExecutionListener implements JobExecutionListener {

    private final EmailProvider emailProvider;

    @Override
    public void beforeJob(JobExecution jobExecution) {

    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        emailProvider.send("admin@study.pcy", "배치 완료 알림", "DormantBatchJob 수행이 완료되었습니다.");
    }
}
