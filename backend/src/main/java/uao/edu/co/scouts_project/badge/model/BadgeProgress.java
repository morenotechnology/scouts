// BadgeProgress.java
package uao.edu.co.scouts_project.badge.model;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "badge_progress")
public class BadgeProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "progress_id")
    private Long progressId;

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    @Column(name = "member_id")
    private Long memberId;

    @Column(name = "badge_id")
    private Long badgeId;

    @Column(name = "activity_id")
    private Long activityId;

    @Column(name = "description")
    private String description;

    @Column(name = "image_object_id")
    private UUID imageObjectId;

    @Column(name = "date")
    private LocalDate date;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private ProgressStatus status;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "progress", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BadgeProgressApproval> approvals = new ArrayList<>();

    // --- Getters y Setters ---
    public Long getProgressId() { return progressId; }
    public void setProgressId(Long progressId) { this.progressId = progressId; }

    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }

    public Long getMemberId() { return memberId; }
    public void setMemberId(Long memberId) { this.memberId = memberId; }

    public Long getBadgeId() { return badgeId; }
    public void setBadgeId(Long badgeId) { this.badgeId = badgeId; }

    public Long getActivityId() { return activityId; }
    public void setActivityId(Long activityId) { this.activityId = activityId; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public UUID getImageObjectId() { return imageObjectId; }
    public void setImageObjectId(UUID imageObjectId) { this.imageObjectId = imageObjectId; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public ProgressStatus getStatus() { return status; }
    public void setStatus(ProgressStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }

    public List<BadgeProgressApproval> getApprovals() { return approvals; }
    public void setApprovals(List<BadgeProgressApproval> approvals) { this.approvals = approvals; }

    public void addApproval(BadgeProgressApproval approval) {
        approvals.add(approval);
        approval.setProgress(this);
    }
}
