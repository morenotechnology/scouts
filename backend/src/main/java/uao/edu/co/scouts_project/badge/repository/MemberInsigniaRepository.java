package uao.edu.co.scouts_project.badge.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uao.edu.co.scouts_project.badge.model.MemberBadge;
import java.util.List;

public interface MemberInsigniaRepository extends JpaRepository<MemberBadge, Long> {
    List<MemberBadge> findByTenantIdAndMemberId(String tenantId, Long memberId);
    List<MemberBadge> findByTenantId(String tenantId);
    boolean existsByTenantIdAndMemberIdAndBadgeId(String tenantId, Long memberId, Long badgeId);
}
