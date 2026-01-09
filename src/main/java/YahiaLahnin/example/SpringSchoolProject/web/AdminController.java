package YahiaLahnin.example.SpringSchoolProject.web;

import YahiaLahnin.example.SpringSchoolProject.dto.SkillDTO;
import YahiaLahnin.example.SpringSchoolProject.dto.UserDTO;
import YahiaLahnin.example.SpringSchoolProject.service.ReviewService;
import YahiaLahnin.example.SpringSchoolProject.service.SkillService;
import YahiaLahnin.example.SpringSchoolProject.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {
    
    private final SkillService skillService;
    private final UserService userService;
    private final ReviewService reviewService;
    
    // Skills Management
    @GetMapping("/skills")
    public String skillsManagement(@RequestParam(required = false) String success,
                                  Model model) {
        List<SkillDTO> skills = skillService.getAllSkills();
        model.addAttribute("skills", skills);
        model.addAttribute("skillDTO", new SkillDTO());
        if (success != null) model.addAttribute("success", success);
        return "admin/skills";
    }
    
    @PostMapping("/skills")
    public String createSkill(@ModelAttribute SkillDTO skillDTO) {
        skillService.createSkill(skillDTO);
        return "redirect:/admin/skills?success=skill_created";
    }
    
    @PostMapping("/skills/{id}/update")
    public String updateSkill(@PathVariable Long id, @ModelAttribute SkillDTO skillDTO) {
        skillService.updateSkill(id, skillDTO);
        return "redirect:/admin/skills?success=skill_updated";
    }
    
    @PostMapping("/skills/{id}/delete")
    public String deleteSkill(@PathVariable Long id) {
        skillService.deleteSkill(id);
        return "redirect:/admin/skills?success=skill_deleted";
    }
    
    // Users Management
    @GetMapping("/users")
    public String usersManagement(@RequestParam(required = false) String success,
                                 Model model) {
        List<UserDTO> users = userService.getAllUsers();
        model.addAttribute("users", users);
        if (success != null) model.addAttribute("success", success);
        return "admin/users";
    }
    
    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return "redirect:/admin/users?success=user_deleted";
    }
    
    // Reviews Management
    @PostMapping("/reviews/{id}/delete")
    public String deleteReview(@PathVariable Long id) {
        reviewService.deleteReview(id);
        return "redirect:/admin?success=review_deleted";
    }
    
    @GetMapping
    public String adminDashboard(@RequestParam(required = false) String success,
                                Model model) {
        if (success != null) model.addAttribute("success", success);
        return "admin/index";
    }
}
