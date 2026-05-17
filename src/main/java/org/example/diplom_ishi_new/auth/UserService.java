package org.example.diplom_ishi_new.auth;

import java.security.SecureRandom;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import org.example.diplom_ishi_new.admin.AdminEditUserForm;
import org.example.diplom_ishi_new.admin.AdminUserForm;
import org.example.diplom_ishi_new.report.TeachingWorkReportRepository;
import org.example.diplom_ishi_new.user.AccountStatus;
import org.example.diplom_ishi_new.user.User;
import org.example.diplom_ishi_new.user.UserRepository;
import org.example.diplom_ishi_new.user.Role;
import org.example.diplom_ishi_new.teacher.CreatedTeacherCredentials;
import org.example.diplom_ishi_new.teacher.TeacherEditForm;
import org.example.diplom_ishi_new.teacher.TeacherForm;
import org.example.diplom_ishi_new.teacher.TeacherProfileForm;
import org.example.diplom_ishi_new.teacher.TeacherProfileUpdateResult;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService implements UserDetailsService {

    private static final String PASSWORD_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789@#$%&*!";
    private static final int MIN_PASSWORD_LENGTH = 8;

    private final UserRepository userRepository;
    private final TeachingWorkReportRepository teachingWorkReportRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecureRandom secureRandom = new SecureRandom();

    public UserService(UserRepository userRepository,
                       TeachingWorkReportRepository teachingWorkReportRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.teachingWorkReportRepository = teachingWorkReportRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void register(RegistrationForm form) {
        validateStrongPassword(form.getPassword());
        User user = new User(form.getUsername().trim(), passwordEncoder.encode(form.getPassword()), form.getUsername().trim(), Role.HEAD);
        user.setFaculty(form.getFaculty().trim());
        user.setStatus(AccountStatus.PENDING);
        userRepository.save(user);
    }

    public boolean usernameExists(String username) {
        return userRepository.existsByUsername(username.trim());
    }

    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email.trim().toLowerCase());
    }

    public CreatedTeacherCredentials createTeacher(TeacherForm form) {
        String username = generateUniqueUsername(form.getFullName());
        String rawPassword = generatePassword();

        User user = new User(username, passwordEncoder.encode(rawPassword), form.getFullName().trim(), Role.TEACHER);
        user.setFaculty(blankToNull(form.getFaculty()));
        user.setDepartment(form.getDepartment().trim());
        user.setPosition(form.getPosition().trim());
        user.setPhoneNumber(form.getPhoneNumber().trim());
        user.setEmail(null);
        user.setVisiblePassword(rawPassword);
        user.setStatus(AccountStatus.ACTIVE);
        userRepository.save(user);

        return new CreatedTeacherCredentials(user.getFullName(), username, rawPassword);
    }

    public List<User> getTeachers() {
        return userRepository.findAll().stream()
                .filter(user -> user.getRole() == Role.TEACHER)
                .toList();
    }

    public List<User> getTeachersByFaculty(String faculty) {
        return getTeachers().stream()
                .filter(user -> sameFaculty(user.getFaculty(), faculty))
                .toList();
    }

    public List<User> getAllUsers() {
        return userRepository.findAll().stream()
                .sorted((left, right) -> left.getUsername().compareToIgnoreCase(right.getUsername()))
                .toList();
    }

    public List<Role> getManageableRoles() {
        return Arrays.asList(Role.HEAD, Role.TEACHER);
    }

    public List<User> getUsersByRoles(List<Role> roles) {
        return userRepository.findAll().stream()
                .filter(user -> roles.contains(user.getRole()))
                .sorted((left, right) -> left.getUsername().compareToIgnoreCase(right.getUsername()))
                .toList();
    }

    public List<User> getUsersByRolesAndFaculty(List<Role> roles, String faculty) {
        return getUsersByRoles(roles).stream()
                .filter(user -> sameFaculty(user.getFaculty(), faculty))
                .toList();
    }

    public List<User> getTeachers(String query) {
        List<User> teachers = getTeachers();
        if (query == null || query.isBlank()) {
            return teachers;
        }
        String normalizedQuery = query.trim().toLowerCase();
        return teachers.stream()
                .filter(user -> {
                    String fullName = user.getFullName() == null ? "" : user.getFullName();
                    String username = user.getUsername() == null ? "" : user.getUsername();
                    return fullName.toLowerCase().contains(normalizedQuery)
                            || username.toLowerCase().contains(normalizedQuery);
                })
                .toList();
    }

    public List<User> getTeachers(String query, String faculty) {
        List<User> teachers = getTeachersByFaculty(faculty);
        if (query == null || query.isBlank()) {
            return teachers;
        }
        String normalizedQuery = query.trim().toLowerCase();
        return teachers.stream()
                .filter(user -> {
                    String fullName = user.getFullName() == null ? "" : user.getFullName();
                    String username = user.getUsername() == null ? "" : user.getUsername();
                    return fullName.toLowerCase().contains(normalizedQuery)
                            || username.toLowerCase().contains(normalizedQuery);
                })
                .toList();
    }

    public TeacherProfileForm buildTeacherProfileForm(User user) {
        TeacherProfileForm form = new TeacherProfileForm();
        form.setFullName(user.getFullName());
        form.setDepartment(user.getDepartment());
        form.setPosition(user.getPosition());
        form.setPhoneNumber(user.getPhoneNumber());
        form.setUsername(user.getUsername());
        form.setEmail(user.getEmail());
        return form;
    }

    public TeacherProfileUpdateResult updateTeacherProfile(User user, TeacherProfileForm form) {
        String newUsername = form.getUsername().trim();
        boolean usernameChanged = !user.getUsername().equals(newUsername);

        user.setFullName(form.getFullName().trim());
        user.setDepartment(form.getDepartment().trim());
        user.setPosition(form.getPosition().trim());
        user.setPhoneNumber(form.getPhoneNumber().trim());
        user.setUsername(newUsername);
        user.setEmail(form.getEmail().trim().toLowerCase());

        userRepository.save(user);
        return new TeacherProfileUpdateResult(usernameChanged, user.getUsername());
    }

    public boolean passwordMatches(User user, String rawPassword) {
        if (rawPassword == null) {
            return false;
        }
        return passwordEncoder.matches(rawPassword, user.getPassword());
    }

    public void changeTeacherPassword(User user, String newPassword) {
        String rawPassword = newPassword.trim();
        validateStrongPassword(rawPassword);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setVisiblePassword(null);
        userRepository.save(user);
    }

    public TeacherEditForm buildTeacherEditForm(User user) {
        TeacherEditForm form = new TeacherEditForm();
        form.setFullName(user.getFullName());
        form.setFaculty(user.getFaculty());
        form.setDepartment(user.getDepartment());
        form.setPosition(user.getPosition());
        form.setPhoneNumber(user.getPhoneNumber());
        form.setUsername(user.getUsername());
        form.setPassword("");
        return form;
    }

    public void updateTeacherByHead(User user, TeacherEditForm form) {
        user.setFullName(form.getFullName().trim());
        user.setFaculty(blankToNull(form.getFaculty()));
        user.setDepartment(form.getDepartment().trim());
        user.setPosition(form.getPosition().trim());
        user.setPhoneNumber(form.getPhoneNumber().trim());
        user.setUsername(form.getUsername().trim());
        if (form.getPassword() != null && !form.getPassword().isBlank()) {
            String rawPassword = form.getPassword().trim();
            validateStrongPassword(rawPassword);
            user.setPassword(passwordEncoder.encode(rawPassword));
        }
        user.setVisiblePassword(null);
        userRepository.save(user);
    }

    public User createUserByAdmin(AdminUserForm form) {
        String username = form.getUsername().trim();
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Bu login band");
        }
        validateStrongPassword(form.getPassword());

        Role role = form.parseRole();
        if (role == Role.ADMIN) {
            throw new IllegalArgumentException("Admin bu paneldan yaratilmaydi");
        }
        User user = new User(username, passwordEncoder.encode(form.getPassword().trim()), form.getFullName().trim(), role);
        user.setFaculty(blankToNull(form.getFaculty()));
        user.setDepartment(blankToNull(form.getDepartment()));
        user.setPosition(blankToNull(form.getPosition()));
        user.setPhoneNumber(blankToNull(form.getPhoneNumber()));
        user.setVisiblePassword(role == Role.TEACHER ? form.getPassword().trim() : null);
        user.setStatus(AccountStatus.ACTIVE);
        userRepository.save(user);
        return user;
    }

    public void updateUserRoleByAdmin(Long userId, Role role, String currentUsername) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("Foydalanuvchi topilmadi"));
        ensureManageableByAdmin(user);
        if (user.getUsername().equals(currentUsername)) {
            throw new IllegalArgumentException("O'zingizning rolingizni bu yerdan o'zgartirib bo'lmaydi");
        }
        if (role == Role.ADMIN) {
            throw new IllegalArgumentException("Bu panel orqali admin rolini berib bo'lmaydi");
        }
        user.setRole(role);
        if (role != Role.TEACHER) {
            user.setVisiblePassword(null);
        }
        userRepository.save(user);
    }

    public AdminEditUserForm buildAdminEditUserForm(User user) {
        ensureManageableByAdmin(user);
        AdminEditUserForm form = new AdminEditUserForm();
        form.setFullName(user.getFullName());
        form.setUsername(user.getUsername());
        form.setFaculty(user.getFaculty());
        form.setDepartment(user.getDepartment());
        form.setPosition(user.getPosition());
        form.setPhoneNumber(user.getPhoneNumber());
        form.setPassword("");
        return form;
    }

    public User findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("Foydalanuvchi topilmadi"));
    }

    public void updateUserByAdmin(Long id, AdminEditUserForm form, String currentUsername) {
        User user = findUserById(id);
        ensureManageableByAdmin(user);
        String newUsername = form.getUsername().trim();
        if (!user.getUsername().equals(newUsername) && userRepository.existsByUsername(newUsername)) {
            throw new IllegalArgumentException("Bu login band");
        }
        if (user.getUsername().equals(currentUsername) && !newUsername.equals(currentUsername)) {
            throw new IllegalArgumentException("Joriy admin loginini bu yerdan o'zgartirib bo'lmaydi");
        }
        user.setFullName(form.getFullName().trim());
        user.setUsername(newUsername);
        user.setFaculty(blankToNull(form.getFaculty()));
        user.setDepartment(blankToNull(form.getDepartment()));
        user.setPosition(blankToNull(form.getPosition()));
        user.setPhoneNumber(blankToNull(form.getPhoneNumber()));
        if (form.getPassword() != null && !form.getPassword().isBlank()) {
            validateStrongPassword(form.getPassword());
            user.setPassword(passwordEncoder.encode(form.getPassword().trim()));
            user.setVisiblePassword(user.getRole() == Role.TEACHER ? form.getPassword().trim() : null);
        }
        userRepository.save(user);
    }

    public void toggleUserActiveByAdmin(Long userId, String currentUsername) {
        User user = findUserById(userId);
        ensureManageableByAdmin(user);
        if (user.getUsername().equals(currentUsername)) {
            throw new IllegalArgumentException("Joriy admin foydalanuvchini bloklab bo'lmaydi");
        }
        if (user.isPending() || user.isBlocked()) {
            user.setStatus(AccountStatus.ACTIVE);
        } else {
            user.setStatus(AccountStatus.BLOCKED);
        }
        userRepository.save(user);
    }

    @Transactional
    public void deleteUserByAdmin(Long userId, String currentUsername) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("Foydalanuvchi topilmadi"));
        ensureManageableByAdmin(user);
        if (user.getUsername().equals(currentUsername)) {
            throw new IllegalArgumentException("Joriy admin foydalanuvchini o'chirib bo'lmaydi");
        }
        if (user.getRole() == Role.TEACHER) {
            teachingWorkReportRepository.deleteByTeacher(user);
        }
        userRepository.delete(user);
    }

    @Transactional
    public void deleteTeacherByHead(Long id) {
        User teacher = findTeacherById(id);
        teachingWorkReportRepository.deleteByTeacher(teacher);
        userRepository.delete(teacher);
    }

    public User findTeacherById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("O'qituvchi topilmadi"));
        if (user.getRole() != Role.TEACHER) {
            throw new UsernameNotFoundException("O'qituvchi topilmadi");
        }
        return user;
    }

    public User findTeacherByIdAndFaculty(Long id, String faculty) {
        User teacher = findTeacherById(id);
        if (!sameFaculty(teacher.getFaculty(), faculty)) {
            throw new UsernameNotFoundException("O'qituvchi topilmadi");
        }
        return teacher;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username.trim())
                .orElseThrow(() -> new UsernameNotFoundException("Foydalanuvchi topilmadi"));

        Role role = user.getRole() == null ? Role.HEAD : user.getRole();

        return org.springframework.security.core.userdetails.User.withUsername(user.getUsername())
                .password(user.getPassword())
                .disabled(user.getStatus() != AccountStatus.ACTIVE)
                .roles(role.name())
                .build();
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username.trim())
                .orElseThrow(() -> new UsernameNotFoundException("Foydalanuvchi topilmadi"));
    }

    public long countByRole(Role role) {
        return userRepository.findAll().stream().filter(user -> user.getRole() == role).count();
    }

    public long countActiveUsers() {
        return userRepository.findAll().stream().filter(user -> user.getStatus() == AccountStatus.ACTIVE).count();
    }

    public long countPendingUsers() {
        return userRepository.findAll().stream().filter(user -> user.getStatus() == AccountStatus.PENDING).count();
    }

    public long countBlockedUsers() {
        return userRepository.findAll().stream().filter(user -> user.getStatus() == AccountStatus.BLOCKED).count();
    }

    public String resetUserPasswordByAdmin(Long userId, String currentUsername) {
        User user = findUserById(userId);
        ensureManageableByAdmin(user);
        if (user.getUsername().equals(currentUsername)) {
            throw new IllegalArgumentException("Joriy admin parolini bu bo'limdan reset qilib bo'lmaydi");
        }
        String rawPassword = generatePassword();
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setVisiblePassword(user.getRole() == Role.TEACHER ? rawPassword : null);
        userRepository.save(user);
        return rawPassword;
    }

    public void recordSuccessfulLogin(String username) {
        userRepository.findByUsername(username.trim()).ifPresent(user -> {
            user.setLastLoginAt(LocalDateTime.now());
            userRepository.save(user);
        });
    }

    private String generateUniqueUsername(String fullName) {
        String base = slugify(fullName);
        String candidate = base;
        int counter = 1;

        while (userRepository.existsByUsername(candidate)) {
            candidate = base + counter;
            counter++;
        }

        return candidate;
    }

    private String slugify(String value) {
        String normalized = Normalizer.normalize(value.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]", "");

        if (normalized.length() < 8) {
            normalized = (normalized + "teacher01").substring(0, 8);
        }

        return normalized;
    }

    private String generatePassword() {
        while (true) {
            StringBuilder builder = new StringBuilder();
            for (int i = 0; i < 12; i++) {
                int index = secureRandom.nextInt(PASSWORD_CHARS.length());
                builder.append(PASSWORD_CHARS.charAt(index));
            }
            String password = builder.toString();
            try {
                validateStrongPassword(password);
                return password;
            } catch (IllegalArgumentException ignored) {
            }
        }
    }

    public void validateStrongPassword(String password) {
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Parol kiritish majburiy");
        }
        String value = password.trim();
        if (value.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Parol kamida 8 ta belgidan iborat bo'lsin");
        }
        boolean hasUpper = value.chars().anyMatch(Character::isUpperCase);
        boolean hasLower = value.chars().anyMatch(Character::isLowerCase);
        boolean hasDigit = value.chars().anyMatch(Character::isDigit);
        boolean hasSpecial = value.chars().anyMatch(ch -> "@#$%&*!".indexOf(ch) >= 0);
        if (!hasUpper || !hasLower || !hasDigit || !hasSpecial) {
            throw new IllegalArgumentException("Parolda katta harf, kichik harf, raqam va maxsus belgi bo'lishi shart");
        }
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    public boolean sameFaculty(String left, String right) {
        String normalizedLeft = left == null ? "" : left.trim();
        String normalizedRight = right == null ? "" : right.trim();
        return normalizedLeft.equalsIgnoreCase(normalizedRight);
    }

    private void ensureManageableByAdmin(User user) {
        if (user.getRole() == Role.ADMIN) {
            throw new IllegalArgumentException("Admin foydalanuvchini bu bo'limdan boshqarib bo'lmaydi");
        }
    }
}
