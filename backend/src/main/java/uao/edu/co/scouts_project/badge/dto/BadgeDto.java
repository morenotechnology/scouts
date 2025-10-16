package uao.edu.co.scouts_project.badge.dto;

import java.util.List;
import java.time.LocalDateTime;

public class BadgeDto {
    public Long badgeId;
    public String tenantId;
    public Long subgroupId;
    public String name;
    public String description;
    public Integer requiredActivitiesCount;
    public Boolean isActive;
    public java.util.UUID imageObjectId;
    public LocalDateTime createdAt;
    public List<BadgeActivityDto> activities;
}
