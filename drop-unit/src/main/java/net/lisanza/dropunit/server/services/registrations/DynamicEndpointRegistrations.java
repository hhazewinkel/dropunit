package net.lisanza.dropunit.server.services.registrations;

import lombok.Getter;
import org.springframework.stereotype.Component;

@Getter
@Component
public class DynamicEndpointRegistrations {

    private final EndpointRegistrationList registrations =
            new EndpointRegistrationList();
}