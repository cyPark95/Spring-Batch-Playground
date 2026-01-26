package pcy.study.playground.skeleton.job;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import pcy.study.playground.skeleton.job.dormant.DormantBatchConfiguration;
import pcy.study.playground.skeleton.core.batch.BatchStatus;
import pcy.study.playground.skeleton.core.batch.Job;
import pcy.study.playground.skeleton.core.batch.JobExecution;
import pcy.study.playground.skeleton.core.batch.JobExecutionListener;
import pcy.study.playground.skeleton.core.tasklet.TaskLetJob;
import pcy.study.playground.skeleton.domain.customer.Customer;
import pcy.study.playground.skeleton.domain.customer.CustomerRepository;
import pcy.study.playground.skeleton.domain.email.EmailProvider;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.stream.LongStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;

@DataJpaTest
@ContextConfiguration(classes = DormantBatchConfiguration.class)
@EntityScan(basePackageClasses = Customer.class)
@EnableJpaRepositories(basePackageClasses = CustomerRepository.class)
class DormantBatchJobTest {

    private static final long DORMANT_CRITERIA_DAYS = Customer.DORMANT_THRESHOLD_DAYS + 1;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private Job job;

    @MockitoBean
    private EmailProvider emailProvider;

    @BeforeEach
    void setup() {
        customerRepository.deleteAll();
    }

    @Test
    @DisplayName("1년 경과 고객 3명과 1년 이내 고객 5명이면, 3명의 고객만 휴면 전환된다.")
    void should_ProcessOnlyThreeCustomers_When_MixedWithActiveCustomers() {
        // given
        LongStream.range(DORMANT_CRITERIA_DAYS - 5, DORMANT_CRITERIA_DAYS + 3).forEach(this::saveCustomer);

        // when
        JobExecution result = job.execute();

        // then
        assertThat(result.getStatus()).isEqualTo(BatchStatus.COMPLETED);

        int dormantCount = customerRepository.countCustomerByStatus(Customer.Status.DORMANT);
        assertThat(dormantCount).isEqualTo(3);
    }

    @Test
    @DisplayName("10명의 고객이 모두 1년 경과 대상이면, 10명 모두 휴면 전환된다.")
    void should_ProcessAllTenCustomers_When_AllAreDormantTargets() {
        // given
        LongStream.range(0, 10).forEach(l -> saveCustomer(DORMANT_CRITERIA_DAYS));

        // when
        JobExecution result = job.execute();

        // then
        assertThat(result.getStatus()).isEqualTo(BatchStatus.COMPLETED);

        int dormantCount = customerRepository.countCustomerByStatus(Customer.Status.DORMANT);
        assertThat(dormantCount).isEqualTo(10);
    }

    @Test
    @DisplayName("조회된 고객이 없는 경우에도 배치는 에러 없이 정상 동작한다.")
    void should_FinishSuccessfully_When_NoCustomersReturned() {
        // when
        JobExecution result = job.execute();

        // then
        assertThat(result.getStatus()).isEqualTo(BatchStatus.COMPLETED);

        int dormantCount = customerRepository.countCustomerByStatus(Customer.Status.DORMANT);
        assertThat(dormantCount).isEqualTo(0);
    }

    @Test
    @DisplayName("배치가 실패하면 Batch 상태는 FAILED를 반환한다.")
    void should_ReturnFailedStatus_When_BatchFailed() {
        // given
        Job failedBatchJob = new TaskLetJob(null, new JobExecutionListener() {
            @Override
            public void beforeJob(JobExecution jobExecution) {
            }

            @Override
            public void afterJob(JobExecution jobExecution) {
            }
        });

        // when
        JobExecution result = failedBatchJob.execute();

        // then
        assertThat(result.getStatus()).isEqualTo(BatchStatus.FAILED);
    }

    @Test
    @DisplayName("마지막 로그인 날짜가 휴면 전환 7일 전인 고객에게 안내 이메일을 발송한다.")
    void should_SendEmail_When_CustomerIsDormantTargetBeforeWeek() {
        // given
        saveCustomer((long) (Customer.DORMANT_THRESHOLD_DAYS - Customer.DORMANT_NOTIFICATION_DAYS));

        // when
        job.execute();

        // then
        verify(emailProvider, org.mockito.Mockito.atLeastOnce()).send(anyString(), anyString(), anyString());
    }

    private void saveCustomer(Long loginMinusDays) {
        try {
            String name = UUID.randomUUID().toString();
            Customer customer = new Customer(name, name + "@study.pcy");
            ReflectionTestUtils.setField(customer, "loginAt", LocalDateTime.now().minusDays(loginMinusDays));
            customerRepository.save(customer);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
