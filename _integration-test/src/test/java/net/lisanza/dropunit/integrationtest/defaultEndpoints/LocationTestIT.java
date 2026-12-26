package net.lisanza.dropunit.integrationtest.defaultEndpoints;

import net.lisanza.dropunit.client.ClientDropUnit;
import net.lisanza.dropunit.integrationtest.BaseRequest;
import org.apache.http.HttpResponse;
import org.apache.http.util.EntityUtils;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.apache.http.HttpHeaders.LOCATION;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.util.MimeTypeUtils.APPLICATION_XML;

public class LocationTestIT extends BaseRequest {

    @Test
    public void shouldRedirect() throws Exception {
        final String url = "/dynamic/path/redirect/remote-setup";
        // setup dropunit endpoint
        ClientDropUnit dropUnit = new ClientDropUnit(DROP_UNIT_HOST).cleanup()
                .withPost(url)
                .withResponse(HttpStatus.FOUND, APPLICATION_XML.toString(), "<xyz></xyz>")
                .withResponseHeader("Location", "https://this.domain.local/returned")
                .drop();

        // invoke message on engine-under-test to use dropunit endpoint
        HttpResponse response = httpClient.invokeHttpPost(url,
                APPLICATION_XML.toString(), "");

        // assert message from engine-under-test
        assertEquals(302, response.getStatusLine().getStatusCode(), url);
        assertNotNull(response.getFirstHeader(LOCATION));
        assertEquals("https://this.domain.local/returned", response.getFirstHeader(LOCATION).getValue());
        String body = EntityUtils.toString(response.getEntity(), "UTF-8");
        assertNotNull(body);
        assertThat(body, containsString(""));

        dropUnit.assertNotFound(0);
    }

    @Test
    public void shouldRedirectByServerConfig() throws Exception {
        final String url = "/default/path/redirect";
        // setup dropunit endpoint
        ClientDropUnit dropUnit = new ClientDropUnit(DROP_UNIT_HOST).cleanup();

        // invoke message on engine-under-test to use dropunit endpoint
        HttpResponse response = httpClient.invokeHttpPost(url,
                APPLICATION_XML.toString(), "<xyz></xyz>");

        // assert message from engine-under-test
        assertEquals(302, response.getStatusLine().getStatusCode(), url);
        assertNotNull(response.getFirstHeader(LOCATION));
        assertEquals("https://this.domain.local/returned", response.getFirstHeader(LOCATION).getValue());
        String body = EntityUtils.toString(response.getEntity(), "UTF-8");
        assertNotNull(body);
        assertThat(body, containsString(""));

        dropUnit.assertNotFound(0);
    }
}