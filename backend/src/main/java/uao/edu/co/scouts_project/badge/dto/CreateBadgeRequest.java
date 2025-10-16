package uao.edu.co.scouts_project.badge.dto;

import java.util.List;
import java.util.UUID;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.Valid;

public record CreateBadgeRequest(
    String tenantId,
    Long subgroupId,
    @NotBlank String name,
    String description,
    Integer requiredActivitiesCount,
    Boolean isActive,
    UUID imageObjectId,
    @Valid List<ActivityDto> activities
){ }
