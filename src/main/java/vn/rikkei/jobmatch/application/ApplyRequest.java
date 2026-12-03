package vn.rikkei.jobmatch.application;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ApplyRequest(@NotBlank(message = "candidateEmail là bắt buộc") @Email(message = "Email không hợp lệ") String candidateEmail) {
}
