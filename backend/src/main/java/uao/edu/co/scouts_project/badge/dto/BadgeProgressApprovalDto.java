package uao.edu.co.scouts_project.badge.dto;

import java.time.LocalDateTime;

public class BadgeProgressApprovalDto {
    public Long approvalId;
    public Long progressId;
    public Long memberId;
    public Boolean approved;
    public String note;
    public LocalDateTime createdAt;
}
