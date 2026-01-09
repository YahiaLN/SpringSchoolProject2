package YahiaLahnin.example.SpringSchoolProject.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ListingSummaryDTO {
    private Long id;
    private String mentorUsername;
    private String skillName;
    private String skillCategory;
    private String description;
    private Double averageRating;
    private Integer reviewCount;
}
