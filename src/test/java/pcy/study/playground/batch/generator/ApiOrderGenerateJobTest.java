package pcy.study.playground.batch.generator;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.*;
import org.springframework.batch.test.JobLauncherTestUtils;
import org.springframework.batch.test.context.SpringBatchTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@SpringBatchTest
class ApiOrderGenerateJobTest {

    private static final String OUTPUT_DIR = "src/main/resources/datas/";
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Autowired
    private JobLauncherTestUtils jobLauncherTestUtils;

    @Autowired
    private Job apiOrderGeneratedJob;

    private String targetDate;
    private long totalCount;

    @BeforeEach
    void setUp() {
        jobLauncherTestUtils.setJob(apiOrderGeneratedJob);
        targetDate = "20240507";
        totalCount = 10L;
    }

    @AfterEach
    void tearDown() throws IOException {
        LocalDate date = LocalDate.parse(targetDate, formatter);
        for (int i = 0; i < 7; i++) {
            String fileName = date.minusDays(i).format(formatter) + "_api_orders.csv";
            Files.deleteIfExists(Paths.get(OUTPUT_DIR, fileName));
        }
    }

    @DisplayName("apiOrderGenerateJob을 실행하면 7일치의 CSV 파일이 생성된다.")
    @Test
    void apiOrderGenerateJobTest() throws Exception {
        // given
        JobParameters jobParameters = new JobParametersBuilder()
                .addString("targetDate", targetDate)
                .addString("totalCount", String.valueOf(totalCount))
                .toJobParameters();

        // when
        JobExecution jobExecution = jobLauncherTestUtils.launchJob(jobParameters);

        // then
        assertThat(jobExecution.getStatus()).isEqualTo(BatchStatus.COMPLETED);

        LocalDate date = LocalDate.parse(targetDate, formatter);
        for (int i = 0; i < 7; i++) {
            String fileName = date.minusDays(i).format(formatter) + "_api_orders.csv";
            Path filePath = Paths.get(OUTPUT_DIR, fileName);

            assertThat(filePath).exists();

            List<String> lines = Files.readAllLines(filePath);
            assertThat(lines).hasSize((int) totalCount + 1);
            assertThat(lines.getFirst()).isEqualTo("id,customerId,url,state,createdAt");
        }
    }

}
