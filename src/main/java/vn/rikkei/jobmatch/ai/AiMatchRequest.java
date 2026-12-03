package vn.rikkei.jobmatch.ai;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AiMatchRequest(
        @NotBlank(message = "cv là bắt buộc")
        @Size(min = 50, max = 6000, message = "cv phải có độ dài từ 50 đến 6000 ký tự")
        String cv,
        @Min(value = 1, message = "limit phải từ 1 đến 5")
        @Max(value = 5, message = "limit phải từ 1 đến 5")
        Integer limit) {

    public int resolvedLimit() {
        return limit == null ? 3 : limit;
    }
}
