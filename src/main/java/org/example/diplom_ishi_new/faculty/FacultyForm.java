package org.example.diplom_ishi_new.faculty;

import jakarta.validation.constraints.NotBlank;

public class FacultyForm {

    @NotBlank(message = "Fakultet nomini kiriting")
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
