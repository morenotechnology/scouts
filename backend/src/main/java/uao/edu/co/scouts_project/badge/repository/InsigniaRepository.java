package uao.edu.co.scouts_project.badge.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import uao.edu.co.scouts_project.badge.model.Badge;
import java.util.List;

public interface InsigniaRepository extends JpaRepository<Badge, Long>, JpaSpecificationExecutor<Badge> {
    List<Badge> findByTenantId(String tenantId);
}
