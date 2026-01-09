package YahiaLahnin.example.SpringSchoolProject.web;

import YahiaLahnin.example.SpringSchoolProject.dto.CreateReviewDTO;
import YahiaLahnin.example.SpringSchoolProject.dto.MentorshipRequestDTO;
import YahiaLahnin.example.SpringSchoolProject.security.UserDetailsImpl;
import YahiaLahnin.example.SpringSchoolProject.service.MentorshipRequestService;
import YahiaLahnin.example.SpringSchoolProject.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class ProfileController {
    
    private final MentorshipRequestService requestService;
    private final ReviewService reviewService;
    
    @GetMapping("/profile")
    public String profile(@RequestParam(required = false, defaultValue = "sent") String tab,
                         @RequestParam(required = false) String success,
                         @RequestParam(required = false) String error,
                         @AuthenticationPrincipal UserDetailsImpl userDetails,
                         Model model) {
        Long userId = userDetails.getId();
        
        List<MentorshipRequestDTO> sentRequests = requestService.getSentRequests(userId);
        List<MentorshipRequestDTO> receivedRequests = requestService.getReceivedRequests(userId);
        
        model.addAttribute("sentRequests", sentRequests);
        model.addAttribute("receivedRequests", receivedRequests);
        model.addAttribute("activeTab", tab);
        model.addAttribute("currentUserId", userId);
        if (success != null) model.addAttribute("success", success);
        if (error != null) model.addAttribute("error", error);
        
        return "profile/index";
    }
    
    @PostMapping("/request/{id}/accept")
    public String acceptRequest(@PathVariable Long id,
                               @AuthenticationPrincipal UserDetailsImpl userDetails) {
        try {
            requestService.acceptRequest(id, userDetails.getId());
            return "redirect:/profile?tab=received&success=request_accepted";
        } catch (Exception e) {
            return "redirect:/profile?tab=received&error=" + e.getMessage();
        }
    }
    
    @PostMapping("/request/{id}/reject")
    public String rejectRequest(@PathVariable Long id,
                               @AuthenticationPrincipal UserDetailsImpl userDetails) {
        try {
            requestService.rejectRequest(id, userDetails.getId());
            return "redirect:/profile?tab=received&success=request_rejected";
        } catch (Exception e) {
            return "redirect:/profile?tab=received&error=" + e.getMessage();
        }
    }
    
    @PostMapping("/listing/{listingId}/review")
    public String createReview(@PathVariable Long listingId,
                              @RequestParam Integer rating,
                              @RequestParam String comment,
                              @AuthenticationPrincipal UserDetailsImpl userDetails) {
        try {
            CreateReviewDTO dto = new CreateReviewDTO();
            dto.setListingId(listingId);
            dto.setRating(rating);
            dto.setComment(comment);
            reviewService.createReview(userDetails.getId(), dto);
            return "redirect:/listing/" + listingId + "?success=Review+created+successfully";
        } catch (Exception e) {
            return "redirect:/listing/" + listingId + "?error=" + e.getMessage().replace(" ", "+");
        }
    }
}
