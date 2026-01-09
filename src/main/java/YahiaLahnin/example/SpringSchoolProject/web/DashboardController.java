package YahiaLahnin.example.SpringSchoolProject.web;

import YahiaLahnin.example.SpringSchoolProject.dto.CreateListingDTO;
import YahiaLahnin.example.SpringSchoolProject.dto.CreateRequestDTO;
import YahiaLahnin.example.SpringSchoolProject.dto.ListingDetailDTO;
import YahiaLahnin.example.SpringSchoolProject.dto.ListingSummaryDTO;
import YahiaLahnin.example.SpringSchoolProject.security.UserDetailsImpl;
import YahiaLahnin.example.SpringSchoolProject.service.MentorshipListingService;
import YahiaLahnin.example.SpringSchoolProject.service.MentorshipRequestService;
import YahiaLahnin.example.SpringSchoolProject.service.SkillService;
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
public class DashboardController {
    
    private final MentorshipListingService listingService;
    private final MentorshipRequestService requestService;
    private final SkillService skillService;
    
    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(required = false) String search,
                           @AuthenticationPrincipal UserDetailsImpl userDetails,
                           Model model) {
        List<ListingSummaryDTO> listings;
        if (search != null && !search.trim().isEmpty()) {
            listings = listingService.searchListings(search);
            model.addAttribute("search", search);
        } else {
            listings = listingService.getAllListings();
        }
        model.addAttribute("listings", listings);
        model.addAttribute("currentUserId", userDetails != null ? userDetails.getId() : null);
        return "dashboard/index";
    }
    
    @GetMapping("/listing/{id}")
    public String listingDetail(@PathVariable Long id,
                                @RequestParam(required = false) String success,
                                @RequestParam(required = false) String error,
                                @AuthenticationPrincipal UserDetailsImpl userDetails,
                                Model model) {
        Long currentUserId = userDetails != null ? userDetails.getId() : null;
        ListingDetailDTO listing = listingService.getListingDetail(id, currentUserId);
        model.addAttribute("listing", listing);
        model.addAttribute("currentUserId", currentUserId);
        if (success != null) model.addAttribute("success", success);
        if (error != null) model.addAttribute("error", error);
        return "dashboard/listing-detail";
    }
    
    @GetMapping("/listing/create")
    public String createListingForm(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                   Model model) {
        model.addAttribute("skills", skillService.getAllSkills());
        model.addAttribute("createListingDTO", new CreateListingDTO());
        return "dashboard/create-listing";
    }
    
    @PostMapping("/listing/create")
    public String createListing(@RequestParam Long skillId,
                               @RequestParam String description,
                               @AuthenticationPrincipal UserDetailsImpl userDetails) {
        try {
            CreateListingDTO dto = new CreateListingDTO();
            dto.setSkillId(skillId);
            dto.setDescription(description);
            listingService.createListing(userDetails.getId(), dto);
            return "redirect:/dashboard?success=Listing+created+successfully";
        } catch (Exception e) {
            return "redirect:/listing/create?error=" + e.getMessage().replace(" ", "+");
        }
    }
    
    @PostMapping("/listing/{id}/request")
    public String createRequest(@PathVariable Long id,
                               @RequestParam(required = false) String requestNote,
                               @AuthenticationPrincipal UserDetailsImpl userDetails) {
        try {
            CreateRequestDTO dto = new CreateRequestDTO();
            dto.setListingId(id);
            dto.setRequestNote(requestNote);
            requestService.createRequest(userDetails.getId(), dto);
            return "redirect:/listing/" + id + "?success=Request+sent+successfully";
        } catch (Exception e) {
            return "redirect:/listing/" + id + "?error=" + e.getMessage().replace(" ", "+");
        }
    }
}
