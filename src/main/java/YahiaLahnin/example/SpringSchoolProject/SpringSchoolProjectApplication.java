package YahiaLahnin.example.SpringSchoolProject;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class SpringSchoolProjectApplication {

	public static void main(String[] args) {
		SpringApplication.run(SpringSchoolProjectApplication.class, args);
	}

}
