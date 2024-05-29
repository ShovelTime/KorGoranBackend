package se.korgoran.screen.queue;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import jakarta.servlet.ServletContext;
import org.apache.catalina.connector.Connector;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


import org.springframework.context.event.EventListener;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.context.ServletContextAware;

import java.io.ByteArrayInputStream;
import java.io.IOException;


import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
@SpringBootApplication
@EnableAsync
public class ScreenQueue extends SpringBootServletInitializer implements ServletContextAware {

    @Value("${FIREBASE_PKEY}")
    private String json;

    private static ServletContext context;
    public static void main(String[] args) {

        java.util.logging.Logger.getLogger("org.apache").setLevel(java.util.logging.Level.ALL);
        SpringApplication.run(ScreenQueue.class, args);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void loadFirebase() throws IOException {
        if(FirebaseApp.getApps().isEmpty()){
            ByteArrayInputStream serviceAccount = new ByteArrayInputStream(json.getBytes());
            FirebaseOptions options = new FirebaseOptions.Builder().setCredentials(GoogleCredentials.fromStream(serviceAccount)).build();
            FirebaseApp.initializeApp(options);
        }
    }

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
        return builder.sources(ScreenQueue.class);
    }
/*
    @Bean
    public WebServerFactoryCustomizer<TomcatServletWebServerFactory> servletContainer() {
        return server -> {
            server.addAdditionalTomcatConnectors(createHttpConnector());
        };
    }

    private Connector createHttpConnector() {
        Connector connector = new Connector("org.apache.coyote.http11.Http11NioProtocol");
        connector.setScheme("http");
        connector.setPort(8080);
        return connector;
    }

 */

    @Override
    public void setServletContext(ServletContext servletContext) {
        ScreenQueue.context = context;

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