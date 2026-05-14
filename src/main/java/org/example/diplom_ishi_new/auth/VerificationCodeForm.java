package org.example.diplom_ishi_new.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class VerificationCodeForm {

    private Long pendingRegistrationId;

    @NotBlank(message = "Tasdiqlash kodi kiritilsin")
    @Pattern(regexp = "\\d{6}", message = "Kod 6 xonali bo'lishi kerak")
    private String code;

    public Long getPendingRegistrationId() {
        return pendingRegistrationId;
    }

    public void setPendingRegistrationId(Long pendingRegistrationId) {
        this.pendingRegistrationId = pendingRegistrationId;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
