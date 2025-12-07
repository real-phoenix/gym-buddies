package com.gymbuddies.dto;

import com.gymbuddies.entity.Membership;
import com.gymbuddies.entity.User;
import java.time.LocalDate;
import java.time.ZoneOffset;

public class MembershipSummary {
    private Long id;
    private String membershipId;
    private int planMonths;
    private LocalDate startDate;
    private LocalDate endDate;
    private String userName;
    private String userEmail;
    private String memberId;

    public MembershipSummary() {}

    public MembershipSummary(Long id, String membershipId, int planMonths, 
                           LocalDate startDate, LocalDate endDate, 
                           String userName, String userEmail, String memberId) {
        this.id = id;
        this.membershipId = membershipId;
        this.planMonths = planMonths;
        this.startDate = startDate;
        this.endDate = endDate;
        this.userName = userName;
        this.userEmail = userEmail;
        this.memberId = memberId;
    }

    public static MembershipSummary from(Membership membership, User user) {
    return new MembershipSummary(
        membership.getId(),
        membership.getMembershipId(),
        membership.getPlanMonths(),
        membership.getStartDate() != null ? membership.getStartDate().atZone(ZoneOffset.UTC).toLocalDate() : null,
        membership.getEndDate() != null ? membership.getEndDate().atZone(ZoneOffset.UTC).toLocalDate() : null,
        user.getName(),
        user.getEmail(),
        user.getMemberId()
    );
}

    // All getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getMembershipId() { return membershipId; }
    public void setMembershipId(String membershipId) { this.membershipId = membershipId; }
    public int getPlanMonths() { return planMonths; }
    public void setPlanMonths(int planMonths) { this.planMonths = planMonths; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }
    public String getMemberId() { return memberId; }
    public void setMemberId(String memberId) { this.memberId = memberId; }
}
