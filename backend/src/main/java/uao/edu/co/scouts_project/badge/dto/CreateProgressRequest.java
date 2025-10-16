package uao.edu.co.scouts_project.badge.dto;

import java.time.LocalDate;
import jakarta.validation.constraints.NotNull;

public record CreateProgressRequest(@NotNull Long badgeId, @NotNull Long activityId, String description, LocalDate date) {}
