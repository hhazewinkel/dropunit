package net.lisanza.dropunit.integrationtest.dynamicEndpoint;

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

public class GetWithParameterTestIT extends BaseRequest {

    @Test
    public void shouldTestStaticConfigurationTestOne() throws Exception {
        final String url = "dynamic/path/and/parameters/dynamic";
        // setup dropunit endpoint
        ClientDropUnit dropUnit = new ClientDropUnit(DROP_UNIT_HOST).cleanup()
                .withGet(url)
                .withResponseOkFromFile(APPLICATION_XML.toString(), RESPONSE_FILE)
                .drop();

        // invoke message on engine-under-test to use dropunit endpoint
        HttpResponse response = httpClient.invokeHttpGet(url);

        // assert message from engine-under-test
        assertEquals(200, response.getStatusLine().getStatusCode(), url);
        String body = EntityUtils.toString(response.getEntity(), "UTF-8");
        assertNotNull(body);
        assertThat(body, containsString("<?xml version=\"1.0\" encoding=\"UTF-8\"?>"));
        assertThat(body, containsString("<pallet>"));
        assertThat(body, containsString("<bag>droppy</bag>"));
        assertThat(body, containsString("</pallet>"));

        dropUnit.assertNotFound(0);
    }

    @Test
    public void shouldTestStaticConfigurationTestTwo() throws Exception {
        final String url = "dynamic/path/and/parameters/dynamic?key=value";
        // setup dropunit endpoint
        ClientDropUnit dropUnit = new ClientDropUnit(DROP_UNIT_HOST).cleanup()
                .withGet("dynamic/path/and/parameters/dynamic")
                .withQueryParameterMatch(true, true)
                .withQueryParameter("key", "value")
                .withResponseOkFromFile(APPLICATION_XML.toString(), RESPONSE_FILE)
                .drop();

        // invoke message on engine-under-test to use dropunit endpoint
        HttpResponse response = httpClient.invokeHttpGet(url);

        // assert message from engine-under-test
        assertEquals(200, response.getStatusLine().getStatusCode(), url);
        String body = EntityUtils.toString(response.getEntity(), "UTF-8");
        assertNotNull(body);
        assertThat(body, containsString("<?xml version=\"1.0\" encoding=\"UTF-8\"?>"));
        assertThat(body, containsString("<pallet>"));
        assertThat(body, containsString("<bag>droppy</bag>"));
        assertThat(body, containsString("</pallet>"));

        dropUnit.assertNotFound(0);
    }

    @Test
    public void shouldTestStaticConfigurationTestThree() throws Exception {
        final String url = "dynamic/path/and/parameters/dynamic?foo=bar";
        // setup dropunit endpoint
        ClientDropUnit dropUnit = new ClientDropUnit(DROP_UNIT_HOST).cleanup()
                .withGet("dynamic/path/and/parameters/dynamic")
                .withQueryParameterMatch(false, false)
                .withQueryParameter("key", "value")
                .withResponseOkFromFile(APPLICATION_XML.toString(), RESPONSE_FILE)
                .drop();

        // invoke message on engine-under-test to use dropunit endpoint
        HttpResponse response = httpClient.invokeHttpGet(url);

        // assert message from engine-under-test
        assertEquals(200, response.getStatusLine().getStatusCode(), url);
        String body = EntityUtils.toString(response.getEntity(), "UTF-8");
        assertNotNull(body);
        assertThat(body, containsString("<?xml version=\"1.0\" encoding=\"UTF-8\"?>"));
        assertThat(body, containsString("<pallet>"));
        assertThat(body, containsString("<bag>droppy</bag>"));
        assertThat(body, containsString("</pallet>"));

        dropUnit.assertNotFound(0);
    }

    @Test
    public void shouldTestStaticConfigurationTestExclude() throws Exception {
        final String url = "dynamic/path/and/parameters/dynamic?key=bar";
        // setup dropunit endpoint
        ClientDropUnit dropUnit = new ClientDropUnit(DROP_UNIT_HOST).cleanup()
                .withGet("dynamic/path/and/parameters/dynamic")
                .withoutQueryParameter("key", "value")
                .withResponseOkFromFile(APPLICATION_XML.toString(), RESPONSE_FILE)
                .drop();

        // invoke message on engine-under-test to use dropunit endpoint
        HttpResponse response = httpClient.invokeHttpGet(url);

        // assert message from engine-under-test
        assertEquals(404, response.getStatusLine().getStatusCode(), url);
        String body = EntityUtils.toString(response.getEntity(), "UTF-8");
        assertNotNull(body);
        assertThat(body, containsString("response: 404 Not Found >> exception"));
        assertThat(body, containsString("missing registration: /dynamic/path/and/parameters/dynamic"));

        dropUnit.assertNotFound(1);
    }
}