package uao.edu.co.scouts_project.badge.dto;

import java.time.LocalDate;

public record PendingProgressDto(Long progressId, Long badgeId, Long activityId, Long memberId, String memberName, String description, String imageUrl, LocalDate date) {}
