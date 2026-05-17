package org.example.diplom_ishi_new.admin;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SystemSettingService {

    private static final String SYSTEM_NAME = "system.name";
    private static final String CURRENT_SEMESTER = "system.currentSemester";
    private static final String SUBMISSION_DEADLINE = "system.submissionDeadline";
    private static final String SELF_REGISTRATION = "system.selfRegistrationEnabled";

    private final SystemSettingRepository systemSettingRepository;

    public SystemSettingService(SystemSettingRepository systemSettingRepository) {
        this.systemSettingRepository = systemSettingRepository;
    }

    public AdminSettingsForm getSettingsForm() {
        AdminSettingsForm form = new AdminSettingsForm();
        form.setSystemName(getValue(SYSTEM_NAME, "Kafedra Monitoring Tizimi"));
        form.setCurrentSemester(getValue(CURRENT_SEMESTER, "2025-2026, 2-semestr"));
        form.setSubmissionDeadline(getValue(SUBMISSION_DEADLINE, "Har oyning 25-sanasi"));
        form.setSelfRegistrationEnabled(Boolean.parseBoolean(getValue(SELF_REGISTRATION, "true")));
        return form;
    }

    @Transactional
    public void saveSettings(AdminSettingsForm form) {
        saveValue(SYSTEM_NAME, trimOrDefault(form.getSystemName(), "Kafedra Monitoring Tizimi"));
        saveValue(CURRENT_SEMESTER, trimOrDefault(form.getCurrentSemester(), "2025-2026, 2-semestr"));
        saveValue(SUBMISSION_DEADLINE, trimOrDefault(form.getSubmissionDeadline(), "Har oyning 25-sanasi"));
        saveValue(SELF_REGISTRATION, String.valueOf(form.isSelfRegistrationEnabled()));
    }

    public boolean isSelfRegistrationEnabled() {
        return Boolean.parseBoolean(getValue(SELF_REGISTRATION, "true"));
    }

    private String getValue(String key, String defaultValue) {
        return systemSettingRepository.findById(key)
                .map(SystemSetting::getSettingValue)
                .filter(value -> value != null && !value.isBlank())
                .orElse(defaultValue);
    }

    private void saveValue(String key, String value) {
        SystemSetting setting = systemSettingRepository.findById(key).orElse(new SystemSetting(key, value));
        setting.setSettingValue(value);
        systemSettingRepository.save(setting);
    }

    private String trimOrDefault(String value, String defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return value.trim();
    }
}
