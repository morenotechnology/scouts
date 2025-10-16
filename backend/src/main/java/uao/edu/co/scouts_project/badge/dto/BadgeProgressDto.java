package uao.edu.co.scouts_project.badge.dto;

import java.time.LocalDate;
import java.util.UUID;

public class BadgeProgressDto {
    public Long progressId;
    public String tenantId;
    public Long memberId;
    public Long badgeId;
    public Long activityId;
    public String description;
    public LocalDate date;
    public UUID imageObjectId;
    public String status; // PENDIENTE, VALIDADA, RECHAZADA
}
