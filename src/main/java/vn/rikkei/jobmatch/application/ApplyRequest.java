package vn.rikkei.jobmatch.application;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ApplyRequest(
        @NotBlank(message = "candidateEmail là bắt buộc")
        @Email(message = "Email không hợp lệ")
        @Size(max = 150, message = "candidateEmail tối đa 150 ký tự")
        String candidateEmail) {
}
