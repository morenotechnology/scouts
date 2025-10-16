package uao.edu.co.scouts_project.badge.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uao.edu.co.scouts_project.badge.model.BadgeProgressApproval;
import java.util.List;

public interface InsigniaProgressApprovalRepository extends JpaRepository<BadgeProgressApproval, Long> {

	List<BadgeProgressApproval> findByProgress_ProgressId(Long progressId);
	boolean existsByProgress_ProgressIdAndMemberId(Long progressId, Long memberId);

}

