package se.korgoran.screen.queue;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.concurrent.Executor;


@SpringBootApplication
@EnableAsync
public class ScreenQueue extends SpringBootServletInitializer {
    public static void main(String[] args) {
        SpringApplication.run(ScreenQueue.class, args);
    }

    @Bean
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(ScreenManager.CHECKPOINT_COUNT);
        executor.setMaxPoolSize(ScreenManager.CHECKPOINT_COUNT * 3);
        executor.setQueueCapacity(500);
        executor.setThreadNamePrefix("ImageUpdate-");
        executor.initialize();
        return executor;
    }

}