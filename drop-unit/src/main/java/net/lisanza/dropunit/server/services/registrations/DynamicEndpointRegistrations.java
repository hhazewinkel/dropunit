package net.lisanza.dropunit.server.services.registrations;

public class DynamicEndpointRegistrations {

    private final EndpointRegistrationList registrations =
            new EndpointRegistrationList();


    public EndpointRegistrationList getRegistrations() {
        return registrations;
    }
}