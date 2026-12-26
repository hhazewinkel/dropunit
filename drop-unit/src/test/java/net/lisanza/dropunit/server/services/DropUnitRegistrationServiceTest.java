package net.lisanza.dropunit.server.services;

import net.lisanza.dropunit.server.config.EndpointsConfiguration;
import net.lisanza.dropunit.server.services.registrations.DynamicEndpointRegistrations;
import net.lisanza.dropunit.server.services.registrations.NotFoundEndpointRegistrations;
import net.lisanza.dropunit.server.services.registrations.StaticEndpointRegistrations;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

public class DropUnitRegistrationServiceTest {

    StaticEndpointRegistrations staticRegistrations;
    DynamicEndpointRegistrations dynamicRegistrations;
    NotFoundEndpointRegistrations notFoundRegistrations;
    EndpointRegistrationService registrationService;

    @BeforeEach
    public void setUp() throws Exception {
        staticRegistrations = new StaticEndpointRegistrations(new EndpointsConfiguration());
        dynamicRegistrations = new DynamicEndpointRegistrations();
        notFoundRegistrations = new NotFoundEndpointRegistrations();
        registrationService = new EndpointRegistrationService(staticRegistrations,
                dynamicRegistrations, notFoundRegistrations);
    }

    @Test
    public void shouldRegisterStaticAndDropAll() {
        staticRegistrations.registerStatic(new DropUnitEndpoint()
                .withUrl("/foo")
                .withResponse(new DropUnitEndpointResponse()
                        .withCode(200)
                        .withBody("")));
        assertNotNull(staticRegistrations.getRegistrations());
        assertNotNull(dynamicRegistrations.getRegistrations());
        assertEquals(1, staticRegistrations.getRegistrations().size());
        assertEquals(0, dynamicRegistrations.getRegistrations().size());
        assertNotNull(registrationService.dropDynamic());
        assertEquals(1, staticRegistrations.getRegistrations().size());
        assertEquals(0, dynamicRegistrations.getRegistrations().size());
    }

    @Test
    public void shouldRegisterDynamicAndDropAll() {
        registrationService.registerDynamic(new DropUnitEndpoint()
                .withUrl("/foo")
                .withResponse(new DropUnitEndpointResponse()
                        .withCode(200)
                        .withBody("")));
        assertNotNull(staticRegistrations.getRegistrations());
        assertNotNull(dynamicRegistrations.getRegistrations());
        assertEquals(0, staticRegistrations.getRegistrations().size());
        assertEquals(1, dynamicRegistrations.getRegistrations().size());
        assertNotNull(registrationService.dropDynamic());
        assertEquals(0, staticRegistrations.getRegistrations().size());
        assertEquals(0, dynamicRegistrations.getRegistrations().size());
    }

    @Test
    public void shouldRegisterStaticAndDeregister() {
        String id = staticRegistrations.registerStatic(new DropUnitEndpoint()
                .withUrl("/foo")
                .withResponse(new DropUnitEndpointResponse()
                        .withCode(200)
                        .withBody("")));
        assertNotNull(staticRegistrations.getRegistrations());
        assertNotNull(dynamicRegistrations.getRegistrations());
        assertEquals(1, staticRegistrations.getRegistrations().size());
        assertEquals(0, dynamicRegistrations.getRegistrations().size());
        assertNull(registrationService.deregister(id));
        assertEquals(1, staticRegistrations.getRegistrations().size());
        assertEquals(0, dynamicRegistrations.getRegistrations().size());
    }

    @Test
    public void shouldRegisterDynamicAndDeregister() {
        String id = registrationService.registerDynamic(new DropUnitEndpoint()
                .withUrl("/foo")
                .withResponse(new DropUnitEndpointResponse()
                        .withCode(200)
                        .withBody("")));
        assertNotNull(staticRegistrations.getRegistrations());
        assertNotNull(dynamicRegistrations.getRegistrations());
        assertEquals(0, staticRegistrations.getRegistrations().size());
        assertEquals(1, dynamicRegistrations.getRegistrations().size());
        assertNotNull(registrationService.deregister(id));
        assertEquals(0, staticRegistrations.getRegistrations().size());
        assertEquals(0, dynamicRegistrations.getRegistrations().size());
    }
}