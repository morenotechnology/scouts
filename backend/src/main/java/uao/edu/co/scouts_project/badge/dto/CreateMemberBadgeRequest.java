package uao.edu.co.scouts_project.badge.dto;

import jakarta.validation.constraints.NotNull;

public record CreateMemberBadgeRequest(String tenantId, @NotNull Long badgeId, Long assignedBy) {}
