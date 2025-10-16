// Badge.java
package uao.edu.co.scouts_project.badge.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "badge")
public class Badge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "badge_id")
    private Long badgeId;

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    // Ahora referenciamos subgrupo por ID (viene de otra BD). No hay @ManyToOne ni FK.
    @Column(name = "subgroup_id")
    private Long subgroupId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description")
    private String description;

    @Column(name = "required_activities_count")
    private Integer requiredActivitiesCount;

    @Column(name = "is_active")
    private Boolean isActive;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "image_object_id")
    private UUID imageObjectId;

    @OneToMany(mappedBy = "badge", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<BadgeActivity> activities = new ArrayList<>();

    // --- Getters y Setters ---

    public Long getBadgeId() { return badgeId; }
    public void setBadgeId(Long badgeId) { this.badgeId = badgeId; }

    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }

    public Long getSubgroupId() { return subgroupId; }
    public void setSubgroupId(Long subgroupId) { this.subgroupId = subgroupId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getRequiredActivitiesCount() { return requiredActivitiesCount; }
    public void setRequiredActivitiesCount(Integer requiredActivitiesCount) { this.requiredActivitiesCount = requiredActivitiesCount; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public List<BadgeActivity> getActivities() { return activities; }
    public void setActivities(List<BadgeActivity> activities) { this.activities = activities; }

    public void addActivity(BadgeActivity activity) {
        activities.add(activity);
        activity.setBadge(this);
        // ensure tenant consistency: propagate tenantId from parent badge to activity when available
        if (this.tenantId != null) {
            activity.setTenantId(this.tenantId);
        }
    }

    public UUID getImageObjectId() { return imageObjectId; }
    public void setImageObjectId(UUID imageObjectId) { this.imageObjectId = imageObjectId; }
}
