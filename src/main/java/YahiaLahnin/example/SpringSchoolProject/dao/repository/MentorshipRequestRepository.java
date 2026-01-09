package YahiaLahnin.example.SpringSchoolProject.dao.repository;

import YahiaLahnin.example.SpringSchoolProject.dao.entity.MentorshipRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MentorshipRequestRepository extends JpaRepository<MentorshipRequest, Long> {
    List<MentorshipRequest> findByMenteeId(Long menteeId);
    List<MentorshipRequest> findByListingId(Long listingId);
    List<MentorshipRequest> findByListingMentorId(Long mentorId);
    Optional<MentorshipRequest> findByMenteeIdAndListingId(Long menteeId, Long listingId);
}
