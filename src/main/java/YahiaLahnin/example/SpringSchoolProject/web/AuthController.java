package YahiaLahnin.example.SpringSchoolProject.web;

import YahiaLahnin.example.SpringSchoolProject.dto.UserDTO;
import YahiaLahnin.example.SpringSchoolProject.dao.repository.RoleRepository;
import YahiaLahnin.example.SpringSchoolProject.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.HashSet;
import java.util.Set;

@Controller
@RequiredArgsConstructor
public class AuthController {
    
    private final UserService userService;
    private final RoleRepository roleRepository;
    
    @GetMapping("/login")
    public String login(@RequestParam(value = "logout", required = false) String logout,
                       @RequestParam(value = "error", required = false) String error,
                       Model model) {
        if (logout != null) {
            model.addAttribute("message", "You have been logged out successfully.");
        }
        if (error != null) {
            model.addAttribute("error", "Invalid username or password.");
        }
        return "auth/login";
    }
    
    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("userDTO", new UserDTO());
        return "auth/register";
    }
    
    @PostMapping("/register")
    public String register(@ModelAttribute UserDTO userDTO,
                          @RequestParam String password,
                          Model model) {
        try {
            Set<String> roles = new HashSet<>();
            roles.add("ROLE_USER");
            userDTO.setRoles(roles);
            userService.createUser(userDTO, password);
            return "redirect:/login?registered=true";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("userDTO", userDTO);
            return "auth/register";
        }
    }
}
