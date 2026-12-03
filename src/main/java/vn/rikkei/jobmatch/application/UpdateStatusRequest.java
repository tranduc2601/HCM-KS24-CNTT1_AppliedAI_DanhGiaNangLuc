package vn.rikkei.jobmatch.application;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record UpdateStatusRequest(
        @NotNull(message = "status là bắt buộc")
        @Pattern(regexp = "SUBMITTED|REVIEWING|REJECTED|HIRED",
                message = "status chỉ nhận SUBMITTED, REVIEWING, REJECTED, HIRED")
        String status) {
}
