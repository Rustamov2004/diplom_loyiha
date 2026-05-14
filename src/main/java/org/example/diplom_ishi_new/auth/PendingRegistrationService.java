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
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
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
        String username = form.getUsername().trim();
        String email = form.getEmail().trim().toLowerCase();

        PendingRegistration pending = pendingRegistrationRepository.findByEmail(email)
                .orElseGet(PendingRegistration::new);

        pending.setUsername(username);
        pending.setEmail(email);
        pending.setEncodedPassword(passwordEncoder.encode(form.getPassword().trim()));
        pending.setVerificationCode(generateCode());
        pending.setCreatedAt(LocalDateTime.now());
        pending.setExpiresAt(LocalDateTime.now().plus(OTP_DURATION));
        PendingRegistration saved = pendingRegistrationRepository.save(pending);
        try {
            sendVerificationEmail(saved);
            return saved;
        } catch (IllegalStateException exception) {
            pendingRegistrationRepository.delete(saved);
            throw exception;
        }
    }

    @Transactional
    public User verifyAndCreateUser(Long pendingId, String code) {
        PendingRegistration pending = pendingRegistrationRepository.findById(pendingId)
                .orElseThrow(() -> new IllegalArgumentException("Tasdiqlash kodi topilmadi"));

        if (pending.getExpiresAt() == null || LocalDateTime.now().isAfter(pending.getExpiresAt())) {
            throw new IllegalStateException("Bu kodning muddati o'tgan");
        }

        if (code == null || !pending.getVerificationCode().equals(code.trim())) {
            throw new IllegalArgumentException("Xato kod kiritildi");
        }

        if (userRepository.existsByUsername(pending.getUsername())) {
            throw new IllegalStateException("Bu login band");
        }

        if (userRepository.existsByEmail(pending.getEmail())) {
            throw new IllegalStateException("Bu email allaqachon ro'yxatdan o'tgan");
        }

        User user = new User(pending.getUsername(), pending.getEncodedPassword(), pending.getUsername(), Role.HEAD);
        user.setEmail(pending.getEmail());
        userRepository.save(user);
        pendingRegistrationRepository.delete(pending);
        return user;
    }

    @Transactional
    public PendingRegistration resendCode(Long pendingId) {
        PendingRegistration pending = pendingRegistrationRepository.findById(pendingId)
                .orElseThrow(() -> new IllegalArgumentException("Tasdiqlash oynasi topilmadi"));
        pending.setVerificationCode(generateCode());
        pending.setCreatedAt(LocalDateTime.now());
        pending.setExpiresAt(LocalDateTime.now().plus(OTP_DURATION));
        PendingRegistration saved = pendingRegistrationRepository.save(pending);
        try {
            sendVerificationEmail(saved);
            return saved;
        } catch (IllegalStateException exception) {
            pendingRegistrationRepository.delete(saved);
            throw exception;
        }
    }

    public boolean emailExistsAnywhere(String email) {
        String normalized = email == null ? "" : email.trim().toLowerCase();
        return userRepository.existsByEmail(normalized) || pendingRegistrationRepository.existsByEmail(normalized);
    }

    public boolean usernameExistsAnywhere(String username) {
        String normalized = username == null ? "" : username.trim();
        return userRepository.existsByUsername(normalized) || pendingRegistrationRepository.existsByUsername(normalized);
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
            SimpleMailMessage message = new SimpleMailMessage();
            if (mailFrom != null && !mailFrom.isBlank()) {
                message.setFrom(mailFrom);
            }
            message.setTo(pending.getEmail());
            message.setSubject("E-Kafedra tasdiqlash kodi");
            message.setText("Sizning tasdiqlash kodingiz: " + pending.getVerificationCode()
                    + "\n\nKod 2 daqiqa davomida amal qiladi.");
            mailSender.send(message);
        } catch (RuntimeException exception) {
            log.error("Registration verification email yuborilmadi: {}", exception.getMessage(), exception);
            throw new IllegalStateException("Emailga kod yuborib bo'lmadi: " + readableMessage(exception));
        }
    }

    private String readableMessage(RuntimeException exception) {
        String message = exception.getMessage();
        if (message == null || message.isBlank()) {
            return "mail serverga ulanishda noma'lum xatolik yuz berdi";
        }
        return message;
    }
}
