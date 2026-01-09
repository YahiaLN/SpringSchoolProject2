package YahiaLahnin.example.SpringSchoolProject.config;

import YahiaLahnin.example.SpringSchoolProject.dao.entity.MentorshipListing;
import YahiaLahnin.example.SpringSchoolProject.dao.entity.Role;
import YahiaLahnin.example.SpringSchoolProject.dao.entity.Skill;
import YahiaLahnin.example.SpringSchoolProject.dao.entity.User;
import YahiaLahnin.example.SpringSchoolProject.dao.repository.MentorshipListingRepository;
import YahiaLahnin.example.SpringSchoolProject.dao.repository.RoleRepository;
import YahiaLahnin.example.SpringSchoolProject.dao.repository.SkillRepository;
import YahiaLahnin.example.SpringSchoolProject.dao.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    private final MentorshipListingRepository listingRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        // Create Roles
        Role userRole = roleRepository.findByName("ROLE_USER").orElseGet(() -> {
            Role role = new Role();
            role.setName("ROLE_USER");
            return roleRepository.save(role);
        });

        Role adminRole = roleRepository.findByName("ROLE_ADMIN").orElseGet(() -> {
            Role role = new Role();
            role.setName("ROLE_ADMIN");
            return roleRepository.save(role);
        });

        // Create Admin User
        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@skillshare.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setBio("System Administrator");
            Set<Role> adminRoles = new HashSet<>();
            adminRoles.add(adminRole);
            adminRoles.add(userRole);
            admin.setRoles(adminRoles);
            userRepository.save(admin);
        }

        // Create Sample Users
        User mentor1 = createUserIfNotExists("mentor1", "mentor1@skillshare.com", "password",
                "Experienced Java developer with 10+ years of experience", userRole);
        User mentor2 = createUserIfNotExists("mentor2", "mentor2@skillshare.com", "password",
                "Full-stack developer specializing in Spring Boot", userRole);
        User mentee1 = createUserIfNotExists("mentee1", "mentee1@skillshare.com", "password",
                "Learning Java and Spring Boot", userRole);

        // Create Sample Skills
        Skill javaSkill = createSkillIfNotExists("Java", "Development");
        Skill springSkill = createSkillIfNotExists("Spring Boot", "Development");
        Skill designSkill = createSkillIfNotExists("UI/UX Design", "Design");

        // Create Sample Listings
        if (listingRepository.count() == 0) {
            MentorshipListing listing1 = new MentorshipListing();
            listing1.setMentor(mentor1);
            listing1.setSkill(javaSkill);
            listing1.setDescription("Learn Java programming from basics to advanced topics. I'll help you understand OOP, collections, streams, and more.");
            listingRepository.save(listing1);

            MentorshipListing listing2 = new MentorshipListing();
            listing2.setMentor(mentor2);
            listing2.setSkill(springSkill);
            listing2.setDescription("Master Spring Boot framework. We'll cover REST APIs, JPA, Security, and building production-ready applications.");
            listingRepository.save(listing2);

            MentorshipListing listing3 = new MentorshipListing();
            listing3.setMentor(mentor1);
            listing3.setSkill(designSkill);
            listing3.setDescription("Learn modern UI/UX design principles and best practices.");
            listingRepository.save(listing3);
        }
    }

    private User createUserIfNotExists(String username, String email, String password, String bio, Role userRole) {
        return userRepository.findByUsername(username).orElseGet(() -> {
            User user = new User();
            user.setUsername(username);
            user.setEmail(email);
            user.setPassword(passwordEncoder.encode(password));
            user.setBio(bio);
            Set<Role> roles = new HashSet<>();
            roles.add(userRole);
            user.setRoles(roles);
            return userRepository.save(user);
        });
    }

    private Skill createSkillIfNotExists(String name, String category) {
        return skillRepository.findByNameContainingIgnoreCase(name).stream()
                .filter(s -> s.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElseGet(() -> {
                    Skill skill = new Skill();
                    skill.setName(name);
                    skill.setCategory(category);
                    return skillRepository.save(skill);
                });
    }
}