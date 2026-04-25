package ke.co.legalbridge.caseservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.data.redis.autoconfigure.DataRedisRepositoriesAutoConfiguration;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(exclude = {
		DataRedisRepositoriesAutoConfiguration.class
})
@ComponentScan(basePackages = {
		"ke.co.legalbridge.caseservice",
		"ke.co.legalbridge.sharedlibraries"
})
@EnableFeignClients(basePackages = "ke.co.legalbridge.caseservice.external.clients")
@EnableScheduling
public class CaseServiceApplication {

	static void main(String[] args) {
		SpringApplication.run(CaseServiceApplication.class, args);
	}

}
