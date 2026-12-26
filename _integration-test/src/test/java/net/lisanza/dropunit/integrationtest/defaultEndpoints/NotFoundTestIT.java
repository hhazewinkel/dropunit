package net.lisanza.dropunit.integrationtest.defaultEndpoints;

import net.lisanza.dropunit.client.ClientDropUnit;
import net.lisanza.dropunit.integrationtest.BaseRequest;
import org.apache.http.HttpResponse;
import org.apache.http.util.EntityUtils;
import org.junit.jupiter.api.Test;

import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.util.MimeTypeUtils.APPLICATION_XML;

public class NotFoundTestIT extends BaseRequest {

    @Test
    public void shouldFailForDifferentUrl() throws Exception {
        final String url = "/different-url-test/path/not-found-1";
        // setup dropunit endpoint
        ClientDropUnit dropUnit = new ClientDropUnit(DROP_UNIT_HOST).cleanup();

        // invoke message on engine-under-test to use dropunit endpoint
        HttpResponse response = httpClient.invokeHttpGet(url);

        // assert message from engine-under-test
        assertEquals(404, response.getStatusLine().getStatusCode(), url);
        String body = EntityUtils.toString(response.getEntity(), "UTF-8");
        assertNotNull(body);
        assertThat(body, containsString("response: 404 Not Found >> exception "));
        assertThat(body, containsString("different-url-test/path/not-found-1"));
        assertThat(body, containsString("missing registration"));

        dropUnit.assertNotFound(1);

        // invoke message on engine-under-test to use dropunit endpoint
        response = httpClient.invokeHttpGet("different-url-test/path/not-found-2");

        // assert message from engine-under-test
        assertEquals(404, response.getStatusLine().getStatusCode(), url);

        dropUnit.assertNotFound(2);
    }

    @Test
    public void shouldFailForDifferentMethod() throws Exception {
        final String url = "different-method-test/path";
        // setup dropunit endpoint
        ClientDropUnit dropUnit = new ClientDropUnit(DROP_UNIT_HOST).cleanup();

        // invoke message on engine-under-test to use dropunit endpoint
        HttpResponse response = httpClient.invokeHttpPost(url,
                APPLICATION_XML.toString(), "<xyz></xyz>");

        // assert message from engine-under-test
        assertEquals(404, response.getStatusLine().getStatusCode(), url);
        String body = EntityUtils.toString(response.getEntity(), "UTF-8");
        assertNotNull(body);
        assertThat(body, containsString("missing registration: /different-method-test/path"));

        dropUnit.assertNotFound(1);

        // invoke message on engine-under-test to use dropunit endpoint
        response = httpClient.invokeHttpDelete("different-method-test/path");

        // assert message from engine-under-test
        assertEquals(404, response.getStatusLine().getStatusCode(), url);

        dropUnit.assertNotFound(2);
    }
}