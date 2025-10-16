package uao.edu.co.scouts_project.badge.mapper;

import java.util.stream.Collectors;

import uao.edu.co.scouts_project.badge.dto.BadgeActivityDto;
import uao.edu.co.scouts_project.badge.dto.BadgeDto;
import uao.edu.co.scouts_project.badge.dto.BadgeProgressApprovalDto;
import uao.edu.co.scouts_project.badge.dto.BadgeProgressDto;
import uao.edu.co.scouts_project.badge.model.Badge;
import uao.edu.co.scouts_project.badge.model.BadgeActivity;
import uao.edu.co.scouts_project.badge.model.BadgeProgress;
import uao.edu.co.scouts_project.badge.model.BadgeProgressApproval;
import uao.edu.co.scouts_project.badge.model.MemberBadge;

public class BadgeMapper {

    public static BadgeDto toDto(Badge e) {
        if (e == null) return null;
        BadgeDto d = new BadgeDto();
        d.badgeId = e.getBadgeId();
        d.tenantId = e.getTenantId();
        d.subgroupId = e.getSubgroupId();
        d.name = e.getName();
        d.description = e.getDescription();
        d.requiredActivitiesCount = e.getRequiredActivitiesCount();
        d.isActive = e.getIsActive();
        d.imageObjectId = e.getImageObjectId();
        d.createdAt = e.getCreatedAt();
        if (e.getActivities() != null) {
            d.activities = e.getActivities().stream().map(BadgeMapper::toDto).collect(Collectors.toList());
        }
        return d;
    }

    public static BadgeActivityDto toDto(BadgeActivity a) {
        if (a == null) return null;
        BadgeActivityDto d = new BadgeActivityDto();
        d.activityId = a.getActivityId();
        if (a.getBadge() != null) d.badgeId = a.getBadge().getBadgeId();
        d.title = a.getTitle();
        d.description = a.getDescription();
        return d;
    }

    public static BadgeProgressDto toDto(BadgeProgress p) {
        if (p == null) return null;
        BadgeProgressDto d = new BadgeProgressDto();
        d.progressId = p.getProgressId();
        d.tenantId = p.getTenantId();
        d.memberId = p.getMemberId();
        d.badgeId = p.getBadgeId();
        d.activityId = p.getActivityId();
        d.description = p.getDescription();
        d.date = p.getDate();
        d.imageObjectId = p.getImageObjectId();
        d.status = p.getStatus() == null ? null : p.getStatus().name();
        return d;
    }

    public static BadgeProgressApprovalDto toDto(BadgeProgressApproval a) {
        if (a == null) return null;
        BadgeProgressApprovalDto d = new BadgeProgressApprovalDto();
        d.approvalId = a.getApprovalId();
        if (a.getProgress() != null) d.progressId = a.getProgress().getProgressId();
        d.memberId = a.getMemberId();
        d.approved = a.getApproved();
        d.note = a.getNote();
        d.createdAt = a.getCreatedAt();
        return d;
    }

    public static uao.edu.co.scouts_project.badge.dto.MemberBadgeDto toDto(MemberBadge m) {
        if (m == null) return null;
        uao.edu.co.scouts_project.badge.dto.MemberBadgeDto d = new uao.edu.co.scouts_project.badge.dto.MemberBadgeDto();
        d.memberBadgeId = m.getMemberBadgeId();
        d.tenantId = m.getTenantId();
        d.memberId = m.getMemberId();
        d.badgeId = m.getBadgeId();
        d.assignedById = m.getAssignedById();
        d.assignedAt = m.getAssignedAt();
        return d;
    }
}
