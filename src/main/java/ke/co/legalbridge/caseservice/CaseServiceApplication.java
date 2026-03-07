package ke.co.legalbridge.caseservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {
		"ke.co.legalbridge.caseservice",
		"ke.co.legalbridge.sharedlibraries"
})
public class CaseServiceApplication {

	static void main(String[] args) {
		SpringApplication.run(CaseServiceApplication.class, args);
	}

}
