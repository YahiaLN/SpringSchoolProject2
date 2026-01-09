package YahiaLahnin.example.SpringSchoolProject.dao.repository;

import YahiaLahnin.example.SpringSchoolProject.dao.entity.MentorshipListing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MentorshipListingRepository extends JpaRepository<MentorshipListing, Long> {
    List<MentorshipListing> findByMentorId(Long mentorId);
    List<MentorshipListing> findBySkillId(Long skillId);
    List<MentorshipListing> findBySkillCategory(String category);
    
    @Query("SELECT ml FROM MentorshipListing ml WHERE " +
           "ml.skill.name LIKE %:search% OR " +
           "ml.skill.category LIKE %:search% OR " +
           "ml.description LIKE %:search% OR " +
           "ml.mentor.username LIKE %:search%")
    List<MentorshipListing> searchListings(@Param("search") String search);
}
