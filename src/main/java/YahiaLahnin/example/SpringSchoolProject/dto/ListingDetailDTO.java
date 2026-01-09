package YahiaLahnin.example.SpringSchoolProject.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ListingDetailDTO {
    private Long id;
    private Long mentorId;
    private String mentorUsername;
    private String mentorEmail;
    private String mentorBio;
    private Long skillId;
    private String skillName;
    private String skillCategory;
    private String description;
    private Double averageRating;
    private Integer reviewCount;
    private List<ReviewDTO> reviews;
    private Boolean canReview;
    private Boolean hasPendingRequest;
}
