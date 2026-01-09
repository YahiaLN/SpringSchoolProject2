package YahiaLahnin.example.SpringSchoolProject.dao.repository;

import YahiaLahnin.example.SpringSchoolProject.dao.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByListingId(Long listingId);
    List<Review> findByMenteeId(Long menteeId);
    Optional<Review> findByMenteeIdAndListingId(Long menteeId, Long listingId);
    
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.listing.id = :listingId")
    Double getAverageRatingByListingId(@Param("listingId") Long listingId);
}
