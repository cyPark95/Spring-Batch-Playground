package pcy.study.playground.skeleton.job.dormant;

import lombok.RequiredArgsConstructor;
import pcy.study.playground.skeleton.core.batch.JobExecution;
import pcy.study.playground.skeleton.core.batch.JobExecutionListener;
import pcy.study.playground.skeleton.domain.email.EmailProvider;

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
