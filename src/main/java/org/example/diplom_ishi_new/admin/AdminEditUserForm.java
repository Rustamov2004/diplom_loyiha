package org.example.diplom_ishi_new.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class AdminEditUserForm {

    @NotBlank(message = "F.I.Sh kiriting")
    private String fullName;

    @NotBlank(message = "Login kiriting")
    @Size(max = 100, message = "Login juda uzun")
    private String username;

    private String password;

    private String faculty;

    private String department;

    private String position;

    @Pattern(
            regexp = "^$|^\\+998\\d{2}-\\d{3}-\\d{2}-\\d{2}$",
            message = "Telefon raqami +998 va 9 ta raqam bilan kiritilsin"
    )
    private String phoneNumber;

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getDepartment() {
        return department;
    }

    public String getFaculty() {
        return faculty;
    }

    public void setFaculty(String faculty) {
        this.faculty = faculty;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
}
