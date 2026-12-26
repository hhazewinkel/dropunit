package net.lisanza.dropunit.server;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;


@ComponentScan(basePackages = {"net.lisanza.dropunit"})
@SpringBootApplication(scanBasePackages = {"net.lisanza.dropunit"})
public class DropUnitApplication {
}