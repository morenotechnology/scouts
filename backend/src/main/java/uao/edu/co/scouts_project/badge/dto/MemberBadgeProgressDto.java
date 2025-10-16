package uao.edu.co.scouts_project.badge.dto;

public class MemberBadgeProgressDto {
    public Long badgeId;
    public String badgeName;
    public Integer requiredActivitiesCount;
    public Integer completedActivitiesCount;
    public Double progressPercent; // 0..100

    public MemberBadgeProgressDto() {}

    public MemberBadgeProgressDto(Long badgeId, String badgeName, Integer required, Integer completed) {
        this.badgeId = badgeId;
        this.badgeName = badgeName;
        this.requiredActivitiesCount = required;
        this.completedActivitiesCount = completed;
        this.progressPercent = required != null && required > 0 ? (completed * 100.0) / required : 0.0;
    }
}
