package pcy.study.playground.batch;

import org.junit.jupiter.api.*;
import org.springframework.batch.core.*;
import org.springframework.batch.test.JobLauncherTestUtils;
import org.springframework.batch.test.context.SpringBatchTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;
import pcy.study.playground.domain.ServicePolicy;
import pcy.study.playground.domain.SettleDetail;
import pcy.study.playground.domain.SettleGroup;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBatchTest
@SpringBootTest
class SettleJobTest {

    private static final String OUTPUT_DIR = "src/main/resources/datas/";

    @Autowired
    private JobLauncherTestUtils jobLauncherTestUtils;

    @Autowired
    private Job settleJob;

    @Autowired
    private JdbcClient jdbcClient;

    private String targetDate;

    @BeforeEach
    void setUp() throws IOException {
        targetDate = "20260123";
        createApiOrdersFile(targetDate);
        jobLauncherTestUtils.setJob(settleJob);
    }

    @AfterEach
    void tearDown() throws IOException {
        deleteApiOrdersFile(targetDate);
    }

    @DisplayName("settleJob을 실행하면 CSV 파일을 읽어 일일 정산 데이터와 주간 정산 데이터 모두 생성한다.")
    @Test
    void settleJobTest() throws Exception {
        // given
        JobParameters jobParameters = new JobParametersBuilder()
                .addString("targetDate", targetDate)
                .toJobParameters();

        // when
        JobExecution jobExecution = jobLauncherTestUtils.launchJob(jobParameters);

        // then
        assertThat(jobExecution.getStatus()).isEqualTo(BatchStatus.COMPLETED);

        // 일일 정산 데이터 검증
        List<SettleDetail> settleDetails = jdbcClient.sql("SELECT id, customer_id, service_id, count, fee, target_date FROM settle_detail").query(SettleDetail.class).list();
        assertThat(settleDetails).hasSize(5);

        LocalDate expectedDate = LocalDate.parse(targetDate, DateTimeFormatter.ofPattern("yyyyMMdd"));

        SettleDetail customer1serviceA = findSettleDetail(settleDetails, 1L, 1L);
        assertThat(customer1serviceA.getCount()).isEqualTo(3);
        assertThat(customer1serviceA.getFee()).isEqualTo(ServicePolicy.A.getFee() * 3L);
        assertThat(customer1serviceA.getTargetDate()).isEqualTo(expectedDate);

        SettleDetail customer1serviceB = findSettleDetail(settleDetails, 1L, 2L);
        assertThat(customer1serviceB.getCount()).isEqualTo(1);
        assertThat(customer1serviceB.getFee()).isEqualTo((long) ServicePolicy.B.getFee());

        SettleDetail customer2serviceC = findSettleDetail(settleDetails, 2L, 3L);
        assertThat(customer2serviceC.getCount()).isEqualTo(2);
        assertThat(customer2serviceC.getFee()).isEqualTo(ServicePolicy.C.getFee() * 2);

        SettleDetail customer3serviceB = findSettleDetail(settleDetails, 3L, 2L);
        assertThat(customer3serviceB.getCount()).isEqualTo(1);
        assertThat(customer3serviceB.getFee()).isEqualTo((long) ServicePolicy.B.getFee());

        SettleDetail customer3serviceD = findSettleDetail(settleDetails, 3L, 4L);
        assertThat(customer3serviceD.getCount()).isEqualTo(1);
        assertThat(customer3serviceD.getFee()).isEqualTo((long) ServicePolicy.D.getFee());

        // 주간 정산 데이터 검증
        List<SettleGroup> settleGroups = jdbcClient.sql("SELECT id, customer_id, service_id, total_count, total_fee FROM settle_group").query(SettleGroup.class).list();
        assertThat(settleGroups).hasSize(5);

        List<SettleGroup> customer1groups = findSettleGroupsByCustomerId(settleGroups, 1L);
        assertThat(customer1groups.stream().mapToLong(SettleGroup::getTotalCount).sum()).isEqualTo(4);
        assertThat(customer1groups.stream().mapToLong(SettleGroup::getTotalFee).sum()).isEqualTo(40);

        List<SettleGroup>  customer2groups = findSettleGroupsByCustomerId(settleGroups, 2L);
        assertThat(customer2groups.stream().mapToLong(SettleGroup::getTotalCount).sum()).isEqualTo(2);
        assertThat(customer2groups.stream().mapToLong(SettleGroup::getTotalFee).sum()).isEqualTo(20);

        List<SettleGroup>  customer3groups = findSettleGroupsByCustomerId(settleGroups, 3L);
        assertThat(customer3groups.stream().mapToLong(SettleGroup::getTotalCount).sum()).isEqualTo(2);
        assertThat(customer3groups.stream().mapToLong(SettleGroup::getTotalFee).sum()).isEqualTo(25);
    }

    private static void createApiOrdersFile(String targetDate) throws IOException {
        List<String> lines = List.of(
                "id,customerId,url,state,createdAt",
                "1,1,/service/a,SUCCESS," + targetDate + "093000",
                "2,1,/service/a,SUCCESS," + targetDate + "093000",
                "3,1,/service/b,SUCCESS," + targetDate + "093000",
                "4,2,/service/c,SUCCESS," + targetDate + "093000",
                "5,2,/service/c,SUCCESS," + targetDate + "093000",
                "6,3,/service/b,SUCCESS," + targetDate + "093000",
                "7,3,/service/d,SUCCESS," + targetDate + "093000",
                "8,1,/service/a,FAIL," + targetDate + "093000",
                "9,1,/service/a,SUCCESS," + targetDate + "093000"
        );

        Path filePath = Paths.get(OUTPUT_DIR, targetDate + "_api_orders.csv");
        Files.createDirectories(filePath.getParent());
        Files.write(filePath, lines);
    }

    private static void deleteApiOrdersFile(String targetDate) throws IOException {
        String fileName = targetDate + "_api_orders.csv";
        Files.deleteIfExists(Paths.get(OUTPUT_DIR, fileName));
    }

    private SettleDetail findSettleDetail(List<SettleDetail> settleDetails, long customerId, long serviceId) {
        return settleDetails.stream()
                .filter(it -> it.getCustomerId() == customerId && it.getServiceId() == serviceId)
                .findFirst()
                .orElseThrow();
    }

    private List<SettleGroup> findSettleGroupsByCustomerId(List<SettleGroup> settleGroups, long customerId) {
        return settleGroups.stream()
                .filter(it -> it.getCustomerId() == customerId)
                .toList();
    }
}
