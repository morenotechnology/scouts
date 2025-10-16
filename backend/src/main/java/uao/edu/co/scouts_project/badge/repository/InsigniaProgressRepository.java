package uao.edu.co.scouts_project.badge.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uao.edu.co.scouts_project.badge.model.BadgeProgress;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import uao.edu.co.scouts_project.badge.model.ProgressStatus;
import java.util.List;

public interface InsigniaProgressRepository extends JpaRepository<BadgeProgress, Long> {
    // prefer enum-based status to avoid mixing String/enum
    List<BadgeProgress> findByTenantIdAndStatus(String tenantId, ProgressStatus status);

    @Query("SELECT COUNT(DISTINCT p.activityId) FROM BadgeProgress p WHERE p.tenantId = :tenantId AND p.memberId = :memberId AND p.badgeId = :badgeId AND p.status = :status")
    long countDistinctActivityIdByTenantIdAndMemberIdAndBadgeIdAndStatus(@Param("tenantId") String tenantId, @Param("memberId") Long memberId, @Param("badgeId") Long badgeId, @Param("status") ProgressStatus status);

    List<BadgeProgress> findByTenantIdAndMemberIdAndBadgeIdAndStatus(String tenantId, Long memberId, Long badgeId, ProgressStatus status);
}
