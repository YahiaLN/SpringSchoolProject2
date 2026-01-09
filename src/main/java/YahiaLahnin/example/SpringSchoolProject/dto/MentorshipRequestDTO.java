package YahiaLahnin.example.SpringSchoolProject.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MentorshipRequestDTO {
    private Long id;
    private Long menteeId;
    private String menteeUsername;
    private Long listingId;
    private String listingSkillName;
    private String listingMentorUsername;
    private String status;
    private String requestNote;
    private LocalDateTime createdAt;
}
