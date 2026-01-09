package YahiaLahnin.example.SpringSchoolProject.service;

import YahiaLahnin.example.SpringSchoolProject.dto.CreateRequestDTO;
import YahiaLahnin.example.SpringSchoolProject.dto.MentorshipRequestDTO;
import YahiaLahnin.example.SpringSchoolProject.dao.entity.MentorshipListing;
import YahiaLahnin.example.SpringSchoolProject.dao.entity.MentorshipRequest;
import YahiaLahnin.example.SpringSchoolProject.dao.entity.User;
import YahiaLahnin.example.SpringSchoolProject.dao.repository.MentorshipListingRepository;
import YahiaLahnin.example.SpringSchoolProject.dao.repository.MentorshipRequestRepository;
import YahiaLahnin.example.SpringSchoolProject.dao.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MentorshipRequestService {
    
    private final MentorshipRequestRepository requestRepository;
    private final MentorshipListingRepository listingRepository;
    private final UserRepository userRepository;
    private final MessageService messageService;
    
    @Transactional
    public MentorshipRequestDTO createRequest(Long menteeId, CreateRequestDTO dto) {
        User mentee = userRepository.findById(menteeId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        MentorshipListing listing = listingRepository.findById(dto.getListingId())
                .orElseThrow(() -> new RuntimeException("Listing not found"));
        
        if (listing.getMentor().getId().equals(menteeId)) {
            throw new RuntimeException("Cannot request mentorship from yourself");
        }
        
        if (requestRepository.findByMenteeIdAndListingId(menteeId, dto.getListingId()).isPresent()) {
            throw new RuntimeException("Request already exists for this listing");
        }
        
        MentorshipRequest request = new MentorshipRequest();
        request.setMentee(mentee);
        request.setListing(listing);
        request.setRequestNote(dto.getRequestNote());
        request.setStatus(MentorshipRequest.RequestStatus.PENDING);
        
        request = requestRepository.save(request);
        return toDTO(request);
    }
    
    @Transactional
    public MentorshipRequestDTO acceptRequest(Long requestId, Long mentorId) {
        MentorshipRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));
        
        if (!request.getListing().getMentor().getId().equals(mentorId)) {
            throw new RuntimeException("Only the mentor can accept this request");
        }
        
        request.setStatus(MentorshipRequest.RequestStatus.ACCEPTED);
        request = requestRepository.save(request);
        
        // Create system message
        messageService.sendSystemMessage(
                request.getListing().getMentor().getId(),
                request.getMentee().getId(),
                "Your mentorship request for " + request.getListing().getSkill().getName() + " has been accepted!"
        );
        
        return toDTO(request);
    }
    
    @Transactional
    public MentorshipRequestDTO rejectRequest(Long requestId, Long mentorId) {
        MentorshipRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));
        
        if (!request.getListing().getMentor().getId().equals(mentorId)) {
            throw new RuntimeException("Only the mentor can reject this request");
        }
        
        request.setStatus(MentorshipRequest.RequestStatus.REJECTED);
        request = requestRepository.save(request);
        return toDTO(request);
    }
    
    public List<MentorshipRequestDTO> getSentRequests(Long menteeId) {
        return requestRepository.findByMenteeId(menteeId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public List<MentorshipRequestDTO> getReceivedRequests(Long mentorId) {
        return requestRepository.findByListingMentorId(mentorId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    private MentorshipRequestDTO toDTO(MentorshipRequest request) {
        return new MentorshipRequestDTO(
                request.getId(),
                request.getMentee().getId(),
                request.getMentee().getUsername(),
                request.getListing().getId(),
                request.getListing().getSkill().getName(),
                request.getListing().getMentor().getUsername(),
                request.getStatus().name(),
                request.getRequestNote(),
                request.getCreatedAt()
        );
    }
}
