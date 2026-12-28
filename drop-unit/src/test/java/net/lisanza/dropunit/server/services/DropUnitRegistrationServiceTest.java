package net.lisanza.dropunit.server.services;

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
    EndpointRegistrationService subject;

    @BeforeEach
    public void setUp() throws Exception {
        staticRegistrations = new StaticEndpointRegistrations();
        dynamicRegistrations = new DynamicEndpointRegistrations();
        notFoundRegistrations = new NotFoundEndpointRegistrations();
        subject = new EndpointRegistrationService(staticRegistrations, dynamicRegistrations, notFoundRegistrations);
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
        assertNotNull(subject.dropDynamic());
        assertEquals(1, staticRegistrations.getRegistrations().size());
        assertEquals(0, dynamicRegistrations.getRegistrations().size());
    }

    @Test
    public void shouldRegisterDynamicAndDropAll() {
        subject.registerDynamic(new DropUnitEndpoint()
                .withUrl("/foo")
                .withResponse(new DropUnitEndpointResponse()
                        .withCode(200)
                        .withBody("")));
        assertNotNull(staticRegistrations.getRegistrations());
        assertNotNull(dynamicRegistrations.getRegistrations());
        assertEquals(0, staticRegistrations.getRegistrations().size());
        assertEquals(1, dynamicRegistrations.getRegistrations().size());
        assertNotNull(subject.dropDynamic());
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
        assertNull(subject.deregister(id));
        assertEquals(1, staticRegistrations.getRegistrations().size());
        assertEquals(0, dynamicRegistrations.getRegistrations().size());
    }

    @Test
    public void shouldRegisterDynamicAndDeregister() {
        String id = subject.registerDynamic(new DropUnitEndpoint()
                .withUrl("/foo")
                .withResponse(new DropUnitEndpointResponse()
                        .withCode(200)
                        .withBody("")));
        assertNotNull(staticRegistrations.getRegistrations());
        assertNotNull(dynamicRegistrations.getRegistrations());
        assertEquals(0, staticRegistrations.getRegistrations().size());
        assertEquals(1, dynamicRegistrations.getRegistrations().size());
        assertNotNull(subject.deregister(id));
        assertEquals(0, staticRegistrations.getRegistrations().size());
        assertEquals(0, dynamicRegistrations.getRegistrations().size());
    }
}