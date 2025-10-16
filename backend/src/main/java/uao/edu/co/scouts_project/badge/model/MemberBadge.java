// MemberBadge.java
package uao.edu.co.scouts_project.badge.model;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "member_badges",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_member_badge_tenant", columnNames = {"tenant_id", "member_id", "badge_id"})
    }
)
public class MemberBadge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "member_badge_id")
    private Long memberBadgeId;

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    @Column(name = "member_id", nullable = false)
    private Long memberId;

    @Column(name = "badge_id", nullable = false)
    private Long badgeId;

    @Column(name = "assigned_by")
    private Long assignedById;

    @CreationTimestamp
    @Column(name = "assigned_at", updatable = false)
    private LocalDateTime assignedAt;

    // Getters y Setters
    public Long getMemberBadgeId() {
        return memberBadgeId;
    }

    public void setMemberBadgeId(Long memberBadgeId) {
        this.memberBadgeId = memberBadgeId;
    }

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    public Long getMemberId() {
        return memberId;
    }

    public void setMemberId(Long memberId) {
        this.memberId = memberId;
    }

    public Long getBadgeId() {
        return badgeId;
    }

    public void setBadgeId(Long badgeId) {
        this.badgeId = badgeId;
    }

    public Long getAssignedById() {
        return assignedById;
    }

    public void setAssignedById(Long assignedById) {
        this.assignedById = assignedById;
    }

    public LocalDateTime getAssignedAt() {
        return assignedAt;
    }
}
