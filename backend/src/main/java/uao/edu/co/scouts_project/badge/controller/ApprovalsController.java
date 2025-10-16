package uao.edu.co.scouts_project.badge.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import uao.edu.co.scouts_project.badge.dto.*;
import uao.edu.co.scouts_project.badge.mapper.BadgeMapper;
import uao.edu.co.scouts_project.badge.model.BadgeProgressApproval;
import uao.edu.co.scouts_project.badge.model.MemberBadge;
import uao.edu.co.scouts_project.badge.service.InsigniaService;
import uao.edu.co.scouts_project.domain.port.PermissionQueryPort;
import uao.edu.co.scouts_project.web.controller.CurrentUser;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
@io.swagger.v3.oas.annotations.tags.Tag(name = "Approvals", description = "Aprobaciones de progresos de insignias")
public class ApprovalsController {

    private final InsigniaService service;
    private PermissionQueryPort permissionQueryPort;

    private static final Logger log = LoggerFactory.getLogger(ApprovalsController.class);

    public ApprovalsController(InsigniaService service, PermissionQueryPort permissionQueryPort) {
        this.service = service;
        this.permissionQueryPort = permissionQueryPort;
    }

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    public void setPermissionQueryPort(PermissionQueryPort permissionQueryPort) { this.permissionQueryPort = permissionQueryPort; }

    // GET /api/progress/{progressId}/approvals
    @GetMapping("/progress/{progressId}/approvals")
    public ResponseEntity<List<BadgeProgressApprovalDto>> listApprovals(@PathVariable Long progressId) {
    var roles = permissionQueryPort == null ? null : permissionQueryPort.getCurrentUserRoles();
    boolean allowed = roles != null && roles.stream().anyMatch(r -> r.equalsIgnoreCase("ADMIN") || r.equalsIgnoreCase("REVIEWER") || r.equalsIgnoreCase("ROLE_ADMIN") || r.equalsIgnoreCase("OWNER"));
        if (!allowed) return ResponseEntity.status(403).build();
        var list = service.listApprovals(progressId);
        return ResponseEntity.ok(list);
    }

    // POST /api/progress/{progressId}/approvals
    @PostMapping("/progress/{progressId}/approvals")
    public ResponseEntity<BadgeProgressApprovalDto> createApproval(@PathVariable Long progressId,
                                                                    @Valid @RequestBody CreateApprovalRequest req) {
        Long currentMemberId = CurrentUser.getCurrentMemberId();
        if (currentMemberId == null) return ResponseEntity.status(401).build();
    var roles = permissionQueryPort == null ? null : permissionQueryPort.getCurrentUserRoles();
    boolean allowed = roles != null && roles.stream().anyMatch(r -> r.equalsIgnoreCase("REVIEWER") || r.equalsIgnoreCase("ROLE_REVIEWER") || r.equalsIgnoreCase("LEADER") || r.equalsIgnoreCase("ROLE_LEADER") || r.equalsIgnoreCase("ADMIN") || r.equalsIgnoreCase("ROLE_ADMIN"));
        if (!allowed) return ResponseEntity.status(403).build();
        if (req == null || req.approved() == null) return ResponseEntity.badRequest().build();
        try {
            BadgeProgressApproval saved = service.createApproval(progressId, req.approved(), req.note(), currentMemberId);
            log.info("Approval created {} for progress {} by member {}", saved.getApprovalId(), progressId, currentMemberId);
            return ResponseEntity.created(URI.create("/api/v1/approvals/" + saved.getApprovalId())).body(BadgeMapper.toDto(saved));
        } catch (org.springframework.web.server.ResponseStatusException ex) {
            return ResponseEntity.status(ex.getStatusCode()).build();
        }
    }

    // PUT /api/approvals/{approvalId} (ADMIN only)
    @PutMapping("/approvals/{approvalId}")
    public ResponseEntity<BadgeProgressApprovalDto> updateApproval(@PathVariable Long approvalId, @RequestBody CreateApprovalRequest req) {
        // For simplicity: only ADMIN via permissionQueryPort allowed
    var roles = permissionQueryPort == null ? null : permissionQueryPort.getCurrentUserRoles();
    boolean isAdmin = roles != null && roles.stream().anyMatch(r -> r.equalsIgnoreCase("ADMIN") || r.equalsIgnoreCase("ROLE_ADMIN"));
        if (!isAdmin) return ResponseEntity.status(403).build();
        // Minimal implementation: load approval, update note only
        var ap = service.getApprovalById(approvalId);
        if (ap == null) return ResponseEntity.notFound().build();
        // only note editable
        ap.setNote(req.note());
        var saved = service.saveApproval(ap);
        return ResponseEntity.ok(BadgeMapper.toDto(saved));
    }

    // GET /api/members/{memberId}/badges
    @GetMapping("/members/{memberId}/badges")
    public ResponseEntity<List<MemberBadgeDto>> getMemberBadges(@PathVariable Long memberId) {
        String tenantId = CurrentUser.getCurrentTenantId();
        if (tenantId == null) return ResponseEntity.badRequest().build();
    var roles = permissionQueryPort == null ? null : permissionQueryPort.getCurrentUserRoles();
    boolean allowed = roles != null && roles.stream().anyMatch(r -> r.equalsIgnoreCase("ADMIN") || r.equalsIgnoreCase("ROLE_ADMIN") || r.equalsIgnoreCase("OWNER"));
        if (!allowed) return ResponseEntity.status(403).build();
        var list = service.getMemberBadges(tenantId, memberId);
        return ResponseEntity.ok(list);
    }

    // POST /api/members/{memberId}/badges
    @PostMapping("/members/{memberId}/badges")
    public ResponseEntity<MemberBadgeDto> assignBadge(@PathVariable Long memberId, @Valid @RequestBody CreateMemberBadgeRequest req) {
        Long currentMemberId = CurrentUser.getCurrentMemberId();
        Long assignedBy = req.assignedBy() == null ? currentMemberId : req.assignedBy();
        if (assignedBy == null) return ResponseEntity.status(401).build();
    var roles = permissionQueryPort == null ? null : permissionQueryPort.getCurrentUserRoles();
    boolean allowed = roles != null && roles.stream().anyMatch(r -> r.equalsIgnoreCase("ADMIN") || r.equalsIgnoreCase("ROLE_ADMIN") || r.equalsIgnoreCase("LEADER") || r.equalsIgnoreCase("ROLE_LEADER"));
        if (!allowed) return ResponseEntity.status(403).build();
    // Enforce tenant consistency: tenant must match CurrentUser's tenant unless ADMIN
    String currentTenant = CurrentUser.getCurrentTenantId();
    boolean isAdmin = roles != null && roles.stream().anyMatch(r -> r.equalsIgnoreCase("ADMIN") || r.equalsIgnoreCase("ROLE_ADMIN") || r.equalsIgnoreCase("OWNER"));
        String tenantToUse = req.tenantId();
        if (currentTenant != null && !currentTenant.isEmpty()) {
            if (tenantToUse != null && !tenantToUse.equals(currentTenant) && !isAdmin) {
                return ResponseEntity.status(403).build();
            }
            tenantToUse = currentTenant;
        }
        try {
            MemberBadge mb = service.assignInsignia(tenantToUse, memberId, req.badgeId(), assignedBy);
            log.info("Manual assign badge {} to member {} by {}", req.badgeId(), memberId, assignedBy);
            return ResponseEntity.status(201).body(BadgeMapper.toDto(mb));
        } catch (org.springframework.web.server.ResponseStatusException ex) {
            return ResponseEntity.status(ex.getStatusCode()).build();
        }
    }

    // DELETE /api/members/{memberId}/badges/{memberBadgeId}
    @DeleteMapping("/members/{memberId}/badges/{memberBadgeId}")
    public ResponseEntity<Void> revokeBadge(@PathVariable Long memberId, @PathVariable Long memberBadgeId) {
        // no deep audit implemented; just delete
        try {
            service.revokeMemberBadge(memberId, memberBadgeId);
            return ResponseEntity.noContent().build();
        } catch (java.util.NoSuchElementException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    // Internal assign endpoint
    @PostMapping("/internal/badges/assign")
    public ResponseEntity<Void> internalAssign(@Valid @RequestBody CreateAssignInternalRequest req) {
        // this endpoint is intended for internal/service usage - no role check here
        service.internalAssignIfEligible(req.tenantId(), req.memberId(), req.badgeId());
        log.debug("Internal assign request tenant={}, member={}, badge={}", req.tenantId(), req.memberId(), req.badgeId());
        return ResponseEntity.ok().build();
    }
}
