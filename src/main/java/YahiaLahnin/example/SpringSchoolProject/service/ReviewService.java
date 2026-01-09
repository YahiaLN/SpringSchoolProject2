package YahiaLahnin.example.SpringSchoolProject.service;

import YahiaLahnin.example.SpringSchoolProject.dto.CreateReviewDTO;
import YahiaLahnin.example.SpringSchoolProject.dto.ReviewDTO;
import YahiaLahnin.example.SpringSchoolProject.dao.entity.MentorshipListing;
import YahiaLahnin.example.SpringSchoolProject.dao.entity.MentorshipRequest;
import YahiaLahnin.example.SpringSchoolProject.dao.entity.Review;
import YahiaLahnin.example.SpringSchoolProject.dao.entity.User;
import YahiaLahnin.example.SpringSchoolProject.dao.repository.MentorshipListingRepository;
import YahiaLahnin.example.SpringSchoolProject.dao.repository.MentorshipRequestRepository;
import YahiaLahnin.example.SpringSchoolProject.dao.repository.ReviewRepository;
import YahiaLahnin.example.SpringSchoolProject.dao.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewService {
    
    private final ReviewRepository reviewRepository;
    private final MentorshipListingRepository listingRepository;
    private final UserRepository userRepository;
    private final MentorshipRequestRepository requestRepository;
    
    @Transactional
    public ReviewDTO createReview(Long menteeId, CreateReviewDTO dto) {
        User mentee = userRepository.findById(menteeId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        MentorshipListing listing = listingRepository.findById(dto.getListingId())
                .orElseThrow(() -> new RuntimeException("Listing not found"));
        
        // Business rule: Can only review if request was ACCEPTED
        MentorshipRequest request = requestRepository.findByMenteeIdAndListingId(menteeId, dto.getListingId())
                .orElseThrow(() -> new RuntimeException("No mentorship request found for this listing"));
        
        if (request.getStatus() != MentorshipRequest.RequestStatus.ACCEPTED) {
            throw new RuntimeException("Can only review listings with accepted mentorship requests");
        }
        
        // Check if review already exists
        if (reviewRepository.findByMenteeIdAndListingId(menteeId, dto.getListingId()).isPresent()) {
            throw new RuntimeException("Review already exists for this listing");
        }
        
        if (dto.getRating() < 1 || dto.getRating() > 5) {
            throw new RuntimeException("Rating must be between 1 and 5");
        }
        
        Review review = new Review();
        review.setMentee(mentee);
        review.setListing(listing);
        review.setRating(dto.getRating());
        review.setComment(dto.getComment());
        
        review = reviewRepository.save(review);
        return toDTO(review);
    }
    
    public List<ReviewDTO> getReviewsByListing(Long listingId) {
        return reviewRepository.findByListingId(listingId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public void deleteReview(Long reviewId) {
        reviewRepository.deleteById(reviewId);
    }
    
    private ReviewDTO toDTO(Review review) {
        return new ReviewDTO(
                review.getId(),
                review.getMentee().getId(),
                review.getMentee().getUsername(),
                review.getListing().getId(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt()
        );
    }
}
