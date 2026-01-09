package YahiaLahnin.example.SpringSchoolProject.service;

import YahiaLahnin.example.SpringSchoolProject.dto.CreateListingDTO;
import YahiaLahnin.example.SpringSchoolProject.dto.ListingDetailDTO;
import YahiaLahnin.example.SpringSchoolProject.dto.ListingSummaryDTO;
import YahiaLahnin.example.SpringSchoolProject.dto.ReviewDTO;
import YahiaLahnin.example.SpringSchoolProject.dao.entity.MentorshipListing;
import YahiaLahnin.example.SpringSchoolProject.dao.entity.MentorshipRequest;
import YahiaLahnin.example.SpringSchoolProject.dao.entity.Review;
import YahiaLahnin.example.SpringSchoolProject.dao.entity.Skill;
import YahiaLahnin.example.SpringSchoolProject.dao.entity.User;
import YahiaLahnin.example.SpringSchoolProject.dao.repository.MentorshipListingRepository;
import YahiaLahnin.example.SpringSchoolProject.dao.repository.MentorshipRequestRepository;
import YahiaLahnin.example.SpringSchoolProject.dao.repository.ReviewRepository;
import YahiaLahnin.example.SpringSchoolProject.dao.repository.SkillRepository;
import YahiaLahnin.example.SpringSchoolProject.dao.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MentorshipListingService {
    
    private final MentorshipListingRepository listingRepository;
    private final ReviewRepository reviewRepository;
    private final MentorshipRequestRepository requestRepository;
    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    
    public List<ListingSummaryDTO> getAllListings() {
        return listingRepository.findAll().stream()
                .map(this::toSummaryDTO)
                .collect(Collectors.toList());
    }
    
    public List<ListingSummaryDTO> searchListings(String search) {
        if (search == null || search.trim().isEmpty()) {
            return getAllListings();
        }
        return listingRepository.searchListings(search).stream()
                .map(this::toSummaryDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public ListingSummaryDTO createListing(Long mentorId, CreateListingDTO dto) {
        User mentor = userRepository.findById(mentorId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Skill skill = skillRepository.findById(dto.getSkillId())
                .orElseThrow(() -> new RuntimeException("Skill not found"));
        
        MentorshipListing listing = new MentorshipListing();
        listing.setMentor(mentor);
        listing.setSkill(skill);
        listing.setDescription(dto.getDescription());
        
        listing = listingRepository.save(listing);
        return toSummaryDTO(listing);
    }
    
    public ListingDetailDTO getListingDetail(Long listingId, Long currentUserId) {
        MentorshipListing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new RuntimeException("Listing not found"));
        
        ListingDetailDTO dto = toDetailDTO(listing);
        
        // Check if user can review (must have accepted request)
        if (currentUserId != null) {
            boolean hasAcceptedRequest = requestRepository.findByMenteeIdAndListingId(currentUserId, listingId)
                    .map(req -> req.getStatus() == MentorshipRequest.RequestStatus.ACCEPTED)
                    .orElse(false);
            dto.setCanReview(hasAcceptedRequest && 
                    reviewRepository.findByMenteeIdAndListingId(currentUserId, listingId).isEmpty());
            
            boolean hasPendingRequest = requestRepository.findByMenteeIdAndListingId(currentUserId, listingId)
                    .map(req -> req.getStatus() == MentorshipRequest.RequestStatus.PENDING)
                    .orElse(false);
            dto.setHasPendingRequest(hasPendingRequest);
        }
        
        return dto;
    }
    
    private ListingSummaryDTO toSummaryDTO(MentorshipListing listing) {
        Double avgRating = reviewRepository.getAverageRatingByListingId(listing.getId());
        Integer reviewCount = reviewRepository.findByListingId(listing.getId()).size();
        
        return new ListingSummaryDTO(
                listing.getId(),
                listing.getMentor().getUsername(),
                listing.getSkill().getName(),
                listing.getSkill().getCategory(),
                listing.getDescription(),
                avgRating,
                reviewCount
        );
    }
    
    private ListingDetailDTO toDetailDTO(MentorshipListing listing) {
        Double avgRating = reviewRepository.getAverageRatingByListingId(listing.getId());
        Integer reviewCount = reviewRepository.findByListingId(listing.getId()).size();
        
        List<ReviewDTO> reviews = reviewRepository.findByListingId(listing.getId()).stream()
                .map(this::toReviewDTO)
                .collect(Collectors.toList());
        
        return new ListingDetailDTO(
                listing.getId(),
                listing.getMentor().getId(),
                listing.getMentor().getUsername(),
                listing.getMentor().getEmail(),
                listing.getMentor().getBio(),
                listing.getSkill().getId(),
                listing.getSkill().getName(),
                listing.getSkill().getCategory(),
                listing.getDescription(),
                avgRating,
                reviewCount,
                reviews,
                false,
                false
        );
    }
    
    private ReviewDTO toReviewDTO(Review review) {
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
