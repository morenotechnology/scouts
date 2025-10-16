package uao.edu.co.scouts_project.badge.dto;

import jakarta.validation.constraints.NotNull;

public record CreateApprovalRequest(@NotNull Boolean approved, String note) {}
