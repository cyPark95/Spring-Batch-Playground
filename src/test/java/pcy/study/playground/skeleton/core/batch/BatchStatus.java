package pcy.study.playground.skeleton.core.batch;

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
