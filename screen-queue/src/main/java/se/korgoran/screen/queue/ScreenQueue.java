package se.korgoran.screen.queue;

import jakarta.servlet.ServletContext;
import org.apache.catalina.connector.Connector;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.context.ServletContextAware;

@Configuration
@SpringBootApplication
public class ScreenQueue extends SpringBootServletInitializer implements ServletContextAware {
    private static ServletContext context;
    public static void main(String[] args) {

        java.util.logging.Logger.getLogger("org.apache").setLevel(java.util.logging.Level.ALL);
        SpringApplication.run(ScreenQueue.class, args);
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
}