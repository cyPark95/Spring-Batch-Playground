package pcy.study.playground.batch;

import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public enum BatchStatus {

    STARTED,
    FAILED,
    COMPLETED,
    ;
}
