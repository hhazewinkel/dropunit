package net.lisanza.dropunit.integrationtest.defaultEndpoints;

import net.lisanza.dropunit.client.ClientDropUnit;
import net.lisanza.dropunit.integrationtest.BaseRequest;
import org.apache.http.HttpResponse;
import org.apache.http.util.EntityUtils;
import org.junit.jupiter.api.Test;

import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hibernate.validator.internal.util.Contracts.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.util.MimeTypeUtils.APPLICATION_XML;

public class FilesGetByPatternsTestIT extends BaseRequest {

    @Test
    public void shouldTestDefaultConfigurationEndpointWithPatternAbc() throws Exception {
        final String url = "default/path/five";
        // setup dropunit endpoint
        ClientDropUnit dropUnit = new ClientDropUnit(DROP_UNIT_HOST).cleanup();

        // invoke message on engine-under-test to use dropunit endpoint
        HttpResponse response = httpClient.invokeHttpPost(url,
                APPLICATION_XML.toString(), "<abc></abc>");

        // assert message from engine-under-test
        assertEquals(200, response.getStatusLine().getStatusCode(), url);
        String body = EntityUtils.toString(response.getEntity(), "UTF-8");
        assertNotNull(body);
        assertThat(body, containsString("<?xml version=\"1.0\" encoding=\"UTF-8\"?>"));
        assertThat(body, containsString("<pallet>"));
        assertThat(body, containsString("<bag>droppy one</bag>"));
        assertThat(body, containsString("</pallet>"));

        new ClientDropUnit(DROP_UNIT_HOST).assertNotFound(0);
    }

    @Test
    public void shouldTestDefaultConfigurationEndpointWithPatternXyz() throws Exception {
        final String url = "default/path/five";
        // setup dropunit endpoint
        ClientDropUnit dropUnit = new ClientDropUnit(DROP_UNIT_HOST).cleanup();

        // invoke message on engine-under-test to use dropunit endpoint
        HttpResponse response = httpClient.invokeHttpPost(url,
                APPLICATION_XML.toString(), "<xyz></xyz>");

        // assert message from engine-under-test
        assertEquals(200, response.getStatusLine().getStatusCode(), url);
        String body = EntityUtils.toString(response.getEntity(), "UTF-8");
        assertNotNull(body);
        assertThat(body, containsString("<?xml version=\"1.0\" encoding=\"UTF-8\"?>"));
        assertThat(body, containsString("<pallet>"));
        assertThat(body, containsString("<bag>droppy two</bag>"));
        assertThat(body, containsString("</pallet>"));

        dropUnit.assertNotFound(0);
    }

    @Test
    public void shouldFailDefaultConfigurationEndpointWithPatterns() throws Exception {
        final String url = "default/path/five";
        // setup dropunit endpoint
        ClientDropUnit dropUnit = new ClientDropUnit(DROP_UNIT_HOST).cleanup();

        // invoke message on engine-under-test to use dropunit endpoint
        HttpResponse response = httpClient.invokeHttpPost(url,
                APPLICATION_XML.toString(), "<should></fail>");

        // assert message from engine-under-test
        assertEquals(404, response.getStatusLine().getStatusCode(), url);

        dropUnit.assertNotFound(1);
    }
}