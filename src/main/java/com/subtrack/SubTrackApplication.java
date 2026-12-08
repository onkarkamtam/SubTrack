package com.subtrack;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.context.annotation.Bean;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

@SpringBootApplication
public class SubTrackApplication extends SpringBootServletInitializer {

    private final Environment environment;

    public SubTrackApplication(Environment environment) {
        this.environment = environment;
    }

    public static void main(String[] args) {
        // Lets Hibernate's Byte Buddy work on very new JDKs (e.g. 24/25); harmless on Java 17/21.
        System.setProperty("net.bytebuddy.experimental", "true");
        SpringApplication.run(SubTrackApplication.class, args);
    }

    // Makes JSP pages work no matter which working directory IntelliJ uses.
    // Without this, running from the outer project folder gives a 404 on every page.
    @Bean
    public WebServerFactoryCustomizer<TomcatServletWebServerFactory> jspDocumentRootCustomizer() {
        return factory -> {
            java.util.List<Path> candidates = new java.util.ArrayList<>();
            try {
                Path classes = Paths.get(SubTrackApplication.class.getProtectionDomain()
                        .getCodeSource().getLocation().toURI());
                // .../SubTrack_Final/target/classes  ->  .../SubTrack_Final/src/main/webapp
                if (classes.getParent() != null && classes.getParent().getParent() != null) {
                    candidates.add(classes.getParent().getParent().resolve("src/main/webapp"));
                }
            } catch (Exception ignored) {
                // fall back to working-directory based candidates below
            }
            Path cwd = Paths.get(System.getProperty("user.dir"));
            candidates.add(cwd.resolve("src/main/webapp"));
            candidates.add(cwd.resolve("SubTrack_Final/src/main/webapp"));
            for (Path candidate : candidates) {
                File dir = candidate.toFile();
                if (dir.isDirectory()) {
                    factory.setDocumentRoot(dir);
                    return;
                }
            }
        };
    }

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(SubTrackApplication.class);
    }

    // Prints the working application URL directly in the IntelliJ Run console.
    @EventListener(ApplicationReadyEvent.class)
    public void printApplicationUrl() {
        String port = environment.getProperty("local.server.port",
                environment.getProperty("server.port", "9090"));
        String contextPath = environment.getProperty("server.servlet.context-path", "");
        System.out.println();
        System.out.println("====================================================");
        System.out.println("                 SUBTRACK IS READY                  ");
        System.out.println("  Application URL: http://localhost:" + port + contextPath);
        System.out.println("====================================================");
        System.out.println();
    }
}
