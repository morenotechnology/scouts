package uao.edu.co.scouts_project.badge.dto;

import jakarta.validation.constraints.NotBlank;

public record ActivityDto(@NotBlank String title, String description) {}
