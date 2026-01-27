package pcy.study.playground.batch.support;

import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersInvalidException;
import org.springframework.batch.core.JobParametersValidator;
import org.springframework.lang.Nullable;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class DateFormatJobParametersValidator implements JobParametersValidator {

    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");
    private final String[] names;

    public DateFormatJobParametersValidator(String[] names) {
        this.names = names;
    }

    @Override
    public void validate(@Nullable JobParameters parameters) throws JobParametersInvalidException {
        for (String name : names) {
            try {
                String parameter = parameters.getString(name);
                LocalDate.parse(parameter, dateTimeFormatter);
            } catch (DateTimeParseException e) {
                throw new JobParametersInvalidException("yyyyMMdd 형식만 지원합니다.");
            }
        }
    }
}
