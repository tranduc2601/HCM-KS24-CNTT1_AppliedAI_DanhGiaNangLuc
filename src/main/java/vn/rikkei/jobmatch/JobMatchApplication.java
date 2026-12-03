package vn.rikkei.jobmatch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import vn.rikkei.jobmatch.ai.LlmProperties;

@SpringBootApplication
@EnableConfigurationProperties(LlmProperties.class)
public class JobMatchApplication {

    public static void main(String[] args) {
        SpringApplication.run(JobMatchApplication.class, args);
    }
}
