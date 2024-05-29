package se.korgoran.runnertracking;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

@SpringBootApplication
public class TrackingApplication extends SpringBootServletInitializer {

    @Value("${DB_PWD}")
    String dbPwd;

    public static void main(String[] args) {
        SpringApplication.run(TrackingApplication.class, args);
    }

}
