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
public class ReviewDTO {
    private Long id;
    private Long menteeId;
    private String menteeUsername;
    private Long listingId;
    private Integer rating;
    private String comment;
    private LocalDateTime createdAt;
}
