package vn.rikkei.jobmatch.ai;

import jakarta.validation.constraints.AssertTrue;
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

    @AssertTrue(message = "cv phải có ít nhất 50 ký tự sau khi bỏ khoảng trắng đầu cuối")
    public boolean isCv() {
        if (cv == null || cv.isBlank()) {
            return true;
        }
        return cv.trim().length() >= 50;
    }

    public int resolvedLimit() {
        return limit == null ? 3 : limit;
    }
}
