package uao.edu.co.scouts_project.badge.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.web.multipart.MultipartFile;
import uao.edu.co.scouts_project.badge.dto.CreateBadgeRequest;
import uao.edu.co.scouts_project.badge.dto.CreateProgressRequest;
import uao.edu.co.scouts_project.badge.dto.PendingProgressDto;
import uao.edu.co.scouts_project.badge.model.*;
import uao.edu.co.scouts_project.badge.repository.*;
import uao.edu.co.scouts_project.storage.service.SupabaseStorageService;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
// removed unused PageImpl import
import org.springframework.data.domain.Pageable;

import uao.edu.co.scouts_project.badge.dto.ActivityDto;
import uao.edu.co.scouts_project.badge.dto.BadgeActivityDto;
import uao.edu.co.scouts_project.badge.mapper.BadgeMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class InsigniaService {

    private static final Logger log = LoggerFactory.getLogger(InsigniaService.class);

    private final InsigniaRepository insigniaRepository;
    private final InsigniaProgressRepository progressRepository;
    private final InsigniaProgressApprovalRepository approvalRepository;
    private final SupabaseStorageService storageService;
    private final MemberInsigniaRepository memberInsigniaRepository;

    public InsigniaService(InsigniaRepository insigniaRepository,
                           InsigniaProgressRepository progressRepository,
                           InsigniaProgressApprovalRepository approvalRepository,
                           SupabaseStorageService storageService,
                           MemberInsigniaRepository memberInsigniaRepository) {
        this.insigniaRepository = insigniaRepository;
        this.progressRepository = progressRepository;
        this.approvalRepository = approvalRepository;
        this.storageService = storageService;
        this.memberInsigniaRepository = memberInsigniaRepository;
    }

    public List<Badge> getInsigniasByTenant(String tenantId) {
        return insigniaRepository.findByTenantId(tenantId);
    }

    public List<uao.edu.co.scouts_project.badge.dto.BadgeDto> getInsigniaDtosByTenant(String tenantId) {
        return getInsigniasByTenant(tenantId).stream().map(BadgeMapper::toDto).toList();
    }

    /** List badges with simple in-memory filtering and pagination. */
    public Page<Badge> listBadges(String tenantId, Long subgroupId, Boolean isActive, String q, Pageable pageable) {
        Specification<Badge> spec = null;
        if (tenantId != null && !tenantId.isEmpty()) {
            Specification<Badge> s = (root, query, cb) -> cb.equal(root.get("tenantId"), tenantId);
            spec = spec == null ? s : spec.and(s);
        }
        if (subgroupId != null) {
            Specification<Badge> s = (root, query, cb) -> cb.equal(root.get("subgroupId"), subgroupId);
            spec = spec == null ? s : spec.and(s);
        }
        if (isActive != null) {
            Specification<Badge> s = (root, query, cb) -> cb.equal(root.get("isActive"), isActive);
            spec = spec == null ? s : spec.and(s);
        }
        if (q != null && !q.isEmpty()) {
            String like = "%" + q.toLowerCase() + "%";
            Specification<Badge> s = (root, query, cb) -> cb.like(cb.lower(root.get("name")), like);
            spec = spec == null ? s : spec.and(s);
        }
        return insigniaRepository.findAll(spec, pageable);
    }

    public Badge getBadgeById(Long badgeId) {
        return insigniaRepository.findById(badgeId).orElseThrow(() -> new java.util.NoSuchElementException("Badge not found"));
    }

    @Transactional
    public Badge updateBadge(Long badgeId, CreateBadgeRequest req) {
        var b = insigniaRepository.findById(badgeId).orElseThrow();
        if (req.name() != null) b.setName(req.name());
        b.setDescription(req.description());
        b.setRequiredActivitiesCount(req.requiredActivitiesCount());
        // corregir actualización de isActive
        if (req.isActive() != null) b.setIsActive(req.isActive());
        if (req.subgroupId() != null) b.setSubgroupId(req.subgroupId());
        if (req.imageObjectId() != null) b.setImageObjectId(req.imageObjectId());
        // imageObjectId and subgroupId handled if provided in request (CreateBadgeRequest currently doesn't have subgroupId as field in record; adapt if needed)
        return insigniaRepository.save(b);
    }

    @Transactional
    public void activateBadge(Long badgeId, boolean active) {
        var b = insigniaRepository.findById(badgeId).orElseThrow();
        b.setIsActive(active);
        insigniaRepository.save(b);
    }

    @Transactional
    public void deleteBadge(Long badgeId) {
        // logical delete preferred
        var b = insigniaRepository.findById(badgeId).orElseThrow();
        b.setIsActive(false);
        insigniaRepository.save(b);
    }

    // Activities CRUD
    @Transactional(readOnly = true)
    public List<BadgeActivityDto> listActivities(Long badgeId) {
        var b = insigniaRepository.findById(badgeId).orElseThrow();
        return b.getActivities().stream().map(BadgeMapper::toDto).collect(Collectors.toList());
    }

    @Transactional
    public BadgeActivityDto createActivity(Long badgeId, ActivityDto dto) {
        var b = insigniaRepository.findById(badgeId).orElseThrow();
        BadgeActivity a = new BadgeActivity();
        a.setTitle(dto.title());
        a.setDescription(dto.description());
        // propagate tenantId from parent badge
        a.setTenantId(b.getTenantId());
        b.addActivity(a);
        insigniaRepository.save(b);
        return BadgeMapper.toDto(a);
    }

    @Transactional
    public BadgeActivityDto updateActivity(Long badgeId, Long activityId, ActivityDto dto) {
        var b = insigniaRepository.findById(badgeId).orElseThrow();
        var act = b.getActivities().stream().filter(x -> x.getActivityId().equals(activityId)).findFirst().orElseThrow();
        act.setTitle(dto.title());
        act.setDescription(dto.description());
        insigniaRepository.save(b);
        return BadgeMapper.toDto(act);
    }

    @Transactional
    public void deleteActivity(Long badgeId, Long activityId) {
        var b = insigniaRepository.findById(badgeId).orElseThrow();
        b.getActivities().removeIf(a -> a.getActivityId().equals(activityId));
        insigniaRepository.save(b);
    }

    @Transactional
    public Badge createInsignia(String tenantId, CreateBadgeRequest req) {
        Badge ins = new Badge();
        ins.setTenantId(tenantId != null ? tenantId : req.tenantId());
        ins.setName(req.name());
        ins.setDescription(req.description());
        ins.setRequiredActivitiesCount(req.requiredActivitiesCount());
        ins.setIsActive(req.isActive() == null ? true : req.isActive());
        ins.setSubgroupId(req.subgroupId());
        ins.setImageObjectId(req.imageObjectId());
        for (var a : req.activities()) {
            BadgeActivity act = new BadgeActivity();
            act.setTitle(a.title());
            act.setDescription(a.description());
            ins.addActivity(act);
        }
        log.info("Creating badge '{}' for tenant {}", req.name(), ins.getTenantId());
        return insigniaRepository.save(ins);
    }

    @Transactional
    public void uploadProgress(String tenantId, CreateProgressRequest req, MultipartFile image, Long memberId) {
        BadgeProgress p = new BadgeProgress();
        p.setTenantId(tenantId);
        p.setMemberId(memberId);
        // find badge by id
        var ins = insigniaRepository.findById(req.badgeId()).orElseThrow();
        // validar que activity pertenece a badge
        if (!activityBelongsToBadge(req.badgeId(), req.activityId())) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "Activity does not belong to badge");
        }
        p.setBadgeId(ins.getBadgeId());
        p.setActivityId(req.activityId());
        p.setDescription(req.description());
        p.setDate(req.date());
        p.setStatus(ProgressStatus.PENDIENTE);
        if (image != null && !image.isEmpty()) {
            UUID objId = storageService.uploadFileAndGetObjectId(image, "badges");
            p.setImageObjectId(objId);
        }
        progressRepository.save(p);
    }

    public List<PendingProgressDto> getPending(String tenantId) {
        var list = progressRepository.findByTenantIdAndStatus(tenantId, ProgressStatus.PENDIENTE);
        return list.stream().map(p -> new PendingProgressDto(p.getProgressId(), p.getBadgeId(), p.getActivityId(), p.getMemberId(), null, p.getDescription(), storageService.getPublicUrlFromObjectId(p.getImageObjectId()), p.getDate())).toList();
    }

    @Transactional
    public void decide(Long progressId, boolean approved, String note, Long reviewerId) {
        var p = progressRepository.findById(progressId).orElseThrow();
        p.setStatus(approved ? ProgressStatus.VALIDADA : ProgressStatus.RECHAZADA);
        progressRepository.save(p);
        BadgeProgressApproval ap = new BadgeProgressApproval();
        ap.setProgress(p);
        ap.setMemberId(reviewerId);
        // propagate tenantId from progress
        ap.setTenantId(p.getTenantId());
        ap.setApproved(approved);
        ap.setNote(note);
        approvalRepository.save(ap);
    }

    public java.util.List<uao.edu.co.scouts_project.badge.dto.BadgeProgressApprovalDto> listApprovals(Long progressId) {
        return approvalRepository.findByProgress_ProgressId(progressId).stream().map(BadgeMapper::toDto).toList();
    }

    @Transactional
    public uao.edu.co.scouts_project.badge.model.BadgeProgressApproval createApproval(Long progressId, boolean approved, String note, Long reviewerId) {
        var p = progressRepository.findById(progressId).orElseThrow();
        // prevent duplicate approval by same reviewer for same progress
        if (approvalRepository.existsByProgress_ProgressIdAndMemberId(progressId, reviewerId)) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT, "Reviewer already decided on this progress");
        }

        // update status
        p.setStatus(approved ? ProgressStatus.VALIDADA : ProgressStatus.RECHAZADA);
        progressRepository.save(p);

        // create approval record
        BadgeProgressApproval ap = new BadgeProgressApproval();
        ap.setProgress(p);
        ap.setMemberId(reviewerId);
        ap.setTenantId(p.getTenantId());
        ap.setApproved(approved);
        ap.setNote(note);
        var saved = approvalRepository.save(ap);

        // if approved, check automatic assignment
        if (approved) {
            try {
                internalAssignIfEligible(p.getTenantId(), p.getMemberId(), p.getBadgeId());
            } catch (Exception ex) {
                // log but don't rollback approval; caller/controller can decide to handle
                System.err.println("internal assign failed: " + ex.getMessage());
            }
        }
        return saved;
    }

    public BadgeProgress getProgressById(Long progressId) {
        return progressRepository.findById(progressId).orElse(null);
    }

    public boolean activityBelongsToBadge(Long badgeId, Long activityId) {
        var b = insigniaRepository.findById(badgeId).orElse(null);
        if (b == null) return false;
        return b.getActivities().stream().anyMatch(a -> a.getActivityId().equals(activityId));
    }

    /** Internal: counts validated progresses and creates member_badge if threshold met (idempotent) */
    @Transactional
    public void internalAssignIfEligible(String tenantId, Long memberId, Long badgeId) {
        if (tenantId == null || memberId == null || badgeId == null) return;
        var badge = insigniaRepository.findById(badgeId).orElseThrow();
        int required = badge.getRequiredActivitiesCount() == null ? 0 : badge.getRequiredActivitiesCount();
        if (required <= 0) return;
        // usar query eficiente para contar actividades distintas validadas
        long count = progressRepository.countDistinctActivityIdByTenantIdAndMemberIdAndBadgeIdAndStatus(tenantId, memberId, badgeId, ProgressStatus.VALIDADA);

        if (count >= required) {
            // create member badge if not exists
            boolean exists = memberInsigniaRepository.existsByTenantIdAndMemberIdAndBadgeId(tenantId, memberId, badgeId);
            if (!exists) {
                MemberBadge mi = new MemberBadge();
                mi.setTenantId(tenantId);
                mi.setMemberId(memberId);
                mi.setBadgeId(badgeId);
                mi.setAssignedById(null);
                try {
                    memberInsigniaRepository.save(mi);
                    log.info("Assigned badge {} to member {} for tenant {} (automatic)", badgeId, memberId, tenantId);
                } catch (org.springframework.dao.DataIntegrityViolationException ex) {
                    // posible race condition, otro hilo creó el registro -> ignorar o transformar a 409
                    throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT, "Member already has this badge");
                }
            }
        }
    }

    @Transactional
    public MemberBadge assignInsignia(String tenantId, Long memberId, Long badgeId, Long assignedBy) {
        var ins = insigniaRepository.findById(badgeId).orElseThrow();
        // prevent duplicate assignment
        if (memberInsigniaRepository.existsByTenantIdAndMemberIdAndBadgeId(tenantId, memberId, badgeId)) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT, "Member already has this badge");
        }
        MemberBadge mi = new MemberBadge();
        mi.setTenantId(tenantId);
        mi.setMemberId(memberId);
        mi.setBadgeId(ins.getBadgeId());
        mi.setAssignedById(assignedBy);
        var saved = memberInsigniaRepository.save(mi);
        log.info("Assigned badge {} to member {} for tenant {} by {}", badgeId, memberId, tenantId, assignedBy);
        return saved;
    }

    public java.util.List<uao.edu.co.scouts_project.badge.dto.MemberBadgeProgressDto> getMemberProgress(String tenantId, Long memberId) {
        var badges = insigniaRepository.findByTenantId(tenantId);
        java.util.List<uao.edu.co.scouts_project.badge.dto.MemberBadgeProgressDto> out = new java.util.ArrayList<>();
        for (var badge : badges) {
            int required = badge.getRequiredActivitiesCount() == null ? 0 : badge.getRequiredActivitiesCount();
        // contar actividades con progress VALIDADA para este miembro y esta badge usando query eficiente
        var validatedList = progressRepository.findByTenantIdAndMemberIdAndBadgeIdAndStatus(tenantId, memberId, badge.getBadgeId(), ProgressStatus.VALIDADA);
        int completed = (int) validatedList.stream().map(p -> p.getActivityId()).distinct().count();
        out.add(new uao.edu.co.scouts_project.badge.dto.MemberBadgeProgressDto(badge.getBadgeId(), badge.getName(), required, completed));
        }
        return out;
    }

    public BadgeProgressApproval getApprovalById(Long approvalId) {
        return approvalRepository.findById(approvalId).orElse(null);
    }

    @Transactional
    public BadgeProgressApproval saveApproval(BadgeProgressApproval ap) {
        return approvalRepository.save(ap);
    }

    public java.util.List<MemberBadge> getMemberBadgesEntities(String tenantId, Long memberId) {
        return memberInsigniaRepository.findByTenantIdAndMemberId(tenantId, memberId);
    }

    public java.util.List<uao.edu.co.scouts_project.badge.dto.MemberBadgeDto> getMemberBadges(String tenantId, Long memberId) {
        return getMemberBadgesEntities(tenantId, memberId).stream().map(BadgeMapper::toDto).toList();
    }

    @Transactional
    public void revokeMemberBadge(Long memberId, Long memberBadgeId) {
        var mb = memberInsigniaRepository.findById(memberBadgeId).orElseThrow();
        if (!mb.getMemberId().equals(memberId)) throw new java.util.NoSuchElementException("MemberBadge not found for member");
        memberInsigniaRepository.deleteById(memberBadgeId);
    }
}
