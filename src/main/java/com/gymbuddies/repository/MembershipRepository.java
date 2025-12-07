package com.gymbuddies.repository;

import com.gymbuddies.entity.Membership;
import com.gymbuddies.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.time.LocalDate;  

public interface MembershipRepository extends JpaRepository<Membership, Long> {
    Optional<Membership> findByMembershipId(String membershipId);
    List<Membership> findByUser(User user);
    
    List<Membership> findByEndDateAfter(LocalDate date);
}
