package net.lisanza.dropunit.server.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.ws.rs.core.MediaType;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class EndpointValidatorTest {

    private EndpointValidator subject;

    @BeforeEach
    public void setUp() throws Exception {
        subject = new EndpointValidator();
    }

    @Test
    public void shouldValidateEmpyContentType() {
        assertDoesNotThrow(() ->
                subject.validateRequestContentType((String) null, (String) null));
        assertDoesNotThrow(() ->
                subject.validateRequestContentType("", null));
        assertDoesNotThrow(() ->
                subject.validateRequestContentType(null, ""));
        assertDoesNotThrow(() ->
                subject.validateRequestContentType("", ""));
    }

    @Test
    public void shouldValidateContentType() {
        assertThrows(Exception.class, () ->
                subject.validateRequestContentType(MediaType.APPLICATION_XML, null));
        assertThrows(Exception.class, () ->
                subject.validateRequestContentType(null, MediaType.APPLICATION_XML));
        assertDoesNotThrow(() ->
                subject.validateRequestContentType(MediaType.APPLICATION_XML, MediaType.APPLICATION_XML));
    }
}
