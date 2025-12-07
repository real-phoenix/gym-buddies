package com.gymbuddies.service;

import com.gymbuddies.entity.Membership;
import com.gymbuddies.repository.MembershipRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class MembershipService {
    private final MembershipRepository membershipRepository;
    public MembershipService(MembershipRepository membershipRepository) { this.membershipRepository = membershipRepository; }

    public List<Membership> allMemberships() { return membershipRepository.findAll(); }
}
