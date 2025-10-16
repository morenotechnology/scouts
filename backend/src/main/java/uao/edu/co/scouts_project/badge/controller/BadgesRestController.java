package uao.edu.co.scouts_project.badge.controller;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import uao.edu.co.scouts_project.badge.dto.*;
import uao.edu.co.scouts_project.badge.mapper.BadgeMapper;
import uao.edu.co.scouts_project.badge.model.Badge;
import uao.edu.co.scouts_project.badge.service.InsigniaService;
import uao.edu.co.scouts_project.web.controller.CurrentUser;
import uao.edu.co.scouts_project.domain.port.PermissionQueryPort;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
@io.swagger.v3.oas.annotations.tags.Tag(name = "Badges", description = "Operaciones sobre insignias/badges")
public class BadgesRestController {

    private final InsigniaService service;
    // PermissionQueryPort is optional to preserve compatibility with tests that don't configure it
    private PermissionQueryPort permissionQueryPort;

    public BadgesRestController(InsigniaService service) { this.service = service; }
    private static final Logger log = LoggerFactory.getLogger(BadgesRestController.class);

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    public void setPermissionQueryPort(PermissionQueryPort permissionQueryPort) { this.permissionQueryPort = permissionQueryPort; }

    @GetMapping("/badges")
    public ResponseEntity<List<BadgeDto>> list(@RequestParam(required = false) String tenantId,
                                               @RequestParam(required = false) Long subgroupId,
                                               @RequestParam(required = false) Boolean isActive,
                                               @RequestParam(required = false) String q,
                                               @RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "20") int size) {
        if (page < 0) page = 0;
        int maxSize = 100;
        if (size <= 0) size = 20;
        if (size > maxSize) size = maxSize;
        Pageable p = PageRequest.of(page, size);
        var pageRes = service.listBadges(tenantId, subgroupId, isActive, q, p);
        var dtoList = pageRes.getContent().stream().map(BadgeMapper::toDto).toList();
        return ResponseEntity.ok()
                .header("X-Total-Count", String.valueOf(pageRes.getTotalElements()))
                .header("X-Total-Pages", String.valueOf(pageRes.getTotalPages()))
                .body(dtoList);
    }

    @GetMapping("/badges/{badgeId}")
    public ResponseEntity<BadgeDto> get(@PathVariable Long badgeId) {
        Badge b = service.getBadgeById(badgeId);
        return ResponseEntity.ok(BadgeMapper.toDto(b));
    }

    @PostMapping("/badges")
    public ResponseEntity<BadgeDto> create(@Valid @RequestBody CreateBadgeRequest req) {
        if (req.name() == null || req.name().isBlank()) return ResponseEntity.badRequest().build();
        if (req.requiredActivitiesCount() != null && req.requiredActivitiesCount() < 0) return ResponseEntity.badRequest().build();
        String currentTenant = CurrentUser.getCurrentTenantId();
        // if current tenant present, enforce it unless user is admin
    var roles = permissionQueryPort == null ? null : permissionQueryPort.getCurrentUserRoles();
    boolean isAdmin = roles != null && roles.stream().anyMatch(r -> r.equalsIgnoreCase("ADMIN") || r.equalsIgnoreCase("ROLE_ADMIN") || r.equalsIgnoreCase("OWNER"));
        String tenantToUse = req.tenantId();
        if (currentTenant != null && !currentTenant.isEmpty()) {
            if (tenantToUse != null && !tenantToUse.equals(currentTenant) && !isAdmin) {
                return ResponseEntity.status(403).build();
            }
            tenantToUse = currentTenant;
        }
        var created = service.createInsignia(tenantToUse, req);
        log.info("Badge created: {} by tenant {}", created.getBadgeId(), tenantToUse);
        return ResponseEntity.created(URI.create("/api/v1/badges/" + created.getBadgeId())).body(BadgeMapper.toDto(created));
    }

    @PutMapping("/badges/{badgeId}")
    public ResponseEntity<BadgeDto> update(@PathVariable Long badgeId, @RequestBody CreateBadgeRequest req) {
        var updated = service.updateBadge(badgeId, req);
        return ResponseEntity.ok(BadgeMapper.toDto(updated));
    }

    @PatchMapping("/badges/{badgeId}/activate")
    public ResponseEntity<Void> activate(@PathVariable Long badgeId, @RequestParam Boolean active) {
        service.activateBadge(badgeId, active != null && active);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/badges/{badgeId}")
    public ResponseEntity<Void> delete(@PathVariable Long badgeId) {
        service.deleteBadge(badgeId);
        return ResponseEntity.noContent().build();
    }

    // Activities
    @GetMapping("/badges/{badgeId}/activities")
    public ResponseEntity<List<BadgeActivityDto>> listActivities(@PathVariable Long badgeId) {
        return ResponseEntity.ok(service.listActivities(badgeId));
    }

    @PostMapping("/badges/{badgeId}/activities")
    public ResponseEntity<BadgeActivityDto> createActivity(@PathVariable Long badgeId, @Valid @RequestBody ActivityDto dto) {
        var created = service.createActivity(badgeId, dto);
        return ResponseEntity.created(URI.create("/api/v1/badges/" + badgeId + "/activities/" + created.activityId)).body(created);
    }

    @PutMapping("/badges/{badgeId}/activities/{activityId}")
    public ResponseEntity<BadgeActivityDto> updateActivity(@PathVariable Long badgeId, @PathVariable Long activityId, @RequestBody ActivityDto dto) {
        var updated = service.updateActivity(badgeId, activityId, dto);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/badges/{badgeId}/activities/{activityId}")
    public ResponseEntity<Void> deleteActivity(@PathVariable Long badgeId, @PathVariable Long activityId) {
        service.deleteActivity(badgeId, activityId);
        return ResponseEntity.noContent().build();
    }
}
