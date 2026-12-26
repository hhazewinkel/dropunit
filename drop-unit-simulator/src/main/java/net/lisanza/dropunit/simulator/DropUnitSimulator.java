package net.lisanza.dropunit.simulator;

import net.lisanza.dropunit.server.DropUnitApplication;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationFailedEvent;
import org.springframework.context.ApplicationListener;

@SpringBootApplication(scanBasePackages = {"net.lisanza.dropunit"})
public class DropUnitSimulator extends DropUnitApplication {

    public static void main(String[] args) {
        System.err.println(">>> Starting application");
        try {
            SpringApplication application =
                    new SpringApplication(DropUnitApplication.class);
            application.setWebApplicationType(WebApplicationType.SERVLET);
            application.addListeners(
                    (ApplicationListener<ApplicationFailedEvent>) event -> {
                        System.err.println(">>> APPLICATION FAILED");
                        event.getException().printStackTrace(System.err);
                    });

            application.run(args);
            System.err.println(">>> APPLICATION STARTED");
        } catch (Throwable e) {
            System.err.println(">>> EXCEPTION DURING STARTUP");
            e.printStackTrace(System.err);
            System.exit(1);
        }
    }
}
