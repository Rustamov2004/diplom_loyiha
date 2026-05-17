package org.example.diplom_ishi_new.auth;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import org.example.diplom_ishi_new.user.Role;
import org.example.diplom_ishi_new.user.User;
import org.example.diplom_ishi_new.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PendingRegistrationService {

    private static final Duration OTP_DURATION = Duration.ofMinutes(2);
    private static final Logger log = LoggerFactory.getLogger(PendingRegistrationService.class);

    private final PendingRegistrationRepository pendingRegistrationRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;
    private final String mailFrom;
    private final SecureRandom secureRandom = new SecureRandom();

    public PendingRegistrationService(PendingRegistrationRepository pendingRegistrationRepository,
                                      UserRepository userRepository,
                                      PasswordEncoder passwordEncoder,
                                      JavaMailSender mailSender,
                                      @Value("${app.mail.from:}") String mailFrom) {
        this.pendingRegistrationRepository = pendingRegistrationRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
        this.mailFrom = mailFrom;
    }

    @Transactional
    public PendingRegistration createOrRefresh(RegistrationForm form) {
        throw new IllegalStateException("Email orqali tasdiqlash o'chirilgan");
    }

    @Transactional
    public User verifyAndCreateUser(Long pendingId, String code) {
        throw new IllegalStateException("Email orqali tasdiqlash o'chirilgan");
    }

    @Transactional
    public PendingRegistration resendCode(Long pendingId) {
        throw new IllegalStateException("Email orqali tasdiqlash o'chirilgan");
    }

    public boolean emailExistsAnywhere(String email) {
        String normalized = email == null ? "" : email.trim().toLowerCase();
        return userRepository.existsByEmail(normalized);
    }

    public boolean usernameExistsAnywhere(String username) {
        String normalized = username == null ? "" : username.trim();
        return userRepository.existsByUsername(normalized);
    }

    public PendingRegistration getPendingRegistration(Long pendingId) {
        if (pendingId == null) {
            throw new IllegalArgumentException("Tasdiqlash oynasi topilmadi");
        }
        return pendingRegistrationRepository.findById(pendingId)
                .orElseThrow(() -> new IllegalArgumentException("Tasdiqlash oynasi topilmadi"));
    }

    public String maskEmail(String email) {
        if (email == null || email.isBlank() || !email.contains("@")) {
            return email == null ? "" : email;
        }
        String[] parts = email.split("@", 2);
        String local = parts[0];
        String domain = parts[1];
        if (local.length() <= 2) {
            return local.charAt(0) + "***@" + domain;
        }
        return local.substring(0, 2) + "***@" + domain;
    }

    private String generateCode() {
        return String.format("%06d", secureRandom.nextInt(1_000_000));
    }

    private void sendVerificationEmail(PendingRegistration pending) {
        try {
            if (pending.getEmail() == null || pending.getEmail().isBlank()) {
                throw new IllegalStateException("Email manzili topilmadi");
            }

            var message = mailSender.createMimeMessage();
            var helper = new MimeMessageHelper(message, false, "UTF-8");
            if (mailFrom != null && !mailFrom.isBlank()) {
                helper.setFrom(mailFrom.trim());
                helper.setReplyTo(mailFrom.trim());
            }
            helper.setTo(pending.getEmail().trim());
            helper.setSubject("E-Kafedra tasdiqlash kodi");
            helper.setText("""
                    Assalomu alaykum.

                    E-Kafedra tizimida ro'yxatdan o'tishni yakunlash uchun tasdiqlash kodi yuborildi.

                    Tasdiqlash kodi: %s

                    Kod 2 daqiqa davomida amal qiladi.
                    """.formatted(pending.getVerificationCode()), false);
            mailSender.send(message);
        } catch (Exception exception) {
            log.error("Registration verification email yuborilmadi: {}", exception.getMessage(), exception);
            throw new IllegalStateException("Emailga kod yuborib bo'lmadi: " + readableMessage(exception));
        }
    }

    private String readableMessage(Exception exception) {
        String message = exception.getMessage();
        if (message == null || message.isBlank()) {
            return "mail serverga ulanishda noma'lum xatolik yuz berdi";
        }
        return message;
    }

    private void deleteDuplicatePending(PendingRegistration candidate, PendingRegistration keep) {
        if (candidate == null || candidate.getId() == null) {
            return;
        }
        if (keep.getId() != null && keep.getId().equals(candidate.getId())) {
            return;
        }
        pendingRegistrationRepository.delete(candidate);
    }
}
