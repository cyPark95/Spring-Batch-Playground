package pcy.study.playground.skeleton.core.batch;

import lombok.Getter;
import lombok.ToString;

import java.time.LocalDateTime;

@Getter
@ToString
public class JobExecution {

    private BatchStatus status;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    public void start() {
        this.status = BatchStatus.STARTED;
        this.startTime = LocalDateTime.now();
    }

    public void complete() {
        this.status = BatchStatus.COMPLETED;
        this.endTime = LocalDateTime.now();
    }

    public void fail() {
        this.status = BatchStatus.FAILED;
        this.endTime = LocalDateTime.now();
    }
}
