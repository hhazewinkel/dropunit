package net.lisanza.dropunit.server;

import io.dropwizard.core.Application;
import io.dropwizard.core.setup.Environment;
import net.lisanza.dropunit.server.config.DropUnitConfiguration;
import net.lisanza.dropunit.server.health.HealthCheckService;
import net.lisanza.dropunit.server.mappers.ExceptionHandler;
import net.lisanza.dropunit.server.mappers.ValidationHandler;
import net.lisanza.dropunit.server.rest.controlers.DropAssertionController;
import net.lisanza.dropunit.server.rest.controlers.DropRegistrationController;
import net.lisanza.dropunit.server.rest.controlers.DropUnitController;
import net.lisanza.dropunit.server.services.DropUnitCount;
import net.lisanza.dropunit.server.services.EndpointLookupService;
import net.lisanza.dropunit.server.services.EndpointRegistrationService;
import net.lisanza.dropunit.server.services.registrations.DynamicEndpointRegistrations;
import net.lisanza.dropunit.server.services.registrations.NotFoundEndpointRegistrations;
import net.lisanza.dropunit.server.services.registrations.StaticEndpointRegistrations;
import org.glassfish.jersey.logging.LoggingFeature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DropUnitApplication<TypeOfConfiguration extends DropUnitConfiguration> extends Application<TypeOfConfiguration> {

    private static final Logger LOGGER = LoggerFactory.getLogger(DropUnitApplication.class);

    @Override
    public void run(TypeOfConfiguration configuration, Environment environment) {
        // Setup dropunit service
        DropUnitCount dropUnitCount = new DropUnitCount();
        StaticEndpointRegistrations staticRegistrations = new StaticEndpointRegistrations();
        DynamicEndpointRegistrations dynamicRegistrations = new DynamicEndpointRegistrations();
        NotFoundEndpointRegistrations notFoundRegistrations = new NotFoundEndpointRegistrations();
        EndpointRegistrationService registrationService = new EndpointRegistrationService(staticRegistrations,
                dynamicRegistrations, notFoundRegistrations);
        EndpointLookupService lookupService = new EndpointLookupService(staticRegistrations,
                dynamicRegistrations, notFoundRegistrations);

        // handle initial endpoints
        initConfig(configuration, staticRegistrations);

        // Registration of the handlers / mappings
        environment.jersey().register(new ExceptionHandler());
        environment.jersey().register(new ValidationHandler());

        // Logging inbound request/response
        environment.jersey().register(new LoggingFeature(java.util.logging.Logger.getLogger("net.lisanza.dropunit.simulator.logging"),
                LoggingFeature.Verbosity.PAYLOAD_ANY));

        // Registration of the REST controllers
        environment.jersey().register(new DropUnitController(registrationService, lookupService, dropUnitCount));
        environment.jersey().register(new DropRegistrationController(registrationService, dropUnitCount));
        environment.jersey().register(new DropAssertionController(registrationService, dropUnitCount));

        // Registration of the required Dropwizard health checks
        environment.healthChecks().register("HEALTH", new HealthCheckService());
    }

    protected void initConfig(final TypeOfConfiguration config,
                              final StaticEndpointRegistrations staticRegistrations ) {
        staticRegistrations.readConfiguration(config.getEndpoints());
    }
}
