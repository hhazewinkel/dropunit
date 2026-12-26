package net.lisanza.dropunit.server.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.util.MimeTypeUtils.APPLICATION_JSON;
import static org.springframework.util.MimeTypeUtils.APPLICATION_XML;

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
                subject.validateRequestContentType(APPLICATION_XML.toString(), null));
        assertThrows(Exception.class, () ->
                subject.validateRequestContentType(null, APPLICATION_XML.toString()));
        assertThrows(Exception.class, () ->
                subject.validateRequestContentType(APPLICATION_XML.toString(), APPLICATION_JSON.toString()));
    }
}
