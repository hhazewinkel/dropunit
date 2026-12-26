package net.lisanza.dropunit.integrationtest.defaultEndpoints;

import net.lisanza.dropunit.client.ClientDropUnit;
import net.lisanza.dropunit.integrationtest.BaseRequest;
import org.apache.http.Header;
import org.apache.http.HttpResponse;
import org.apache.http.message.BasicHeader;
import org.apache.http.util.EntityUtils;
import org.junit.jupiter.api.Test;

import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.util.MimeTypeUtils.APPLICATION_JSON;

public class FilesGetTestIT extends BaseRequest {

    @Test
    public void shouldTestDefaultConfigurationEndpointOne() throws Exception {
        final String url = "default/path/one";
        // setup dropunit endpoint
        ClientDropUnit dropUnit = new ClientDropUnit(DROP_UNIT_HOST).cleanup();

        // invoke message on engine-under-test to use dropunit endpoint
        HttpResponse response = httpClient.invokeHttpGet(url);

        // assert message from engine-under-test
        assertEquals(200, response.getStatusLine().getStatusCode(), url);
        String body = EntityUtils.toString(response.getEntity(), "UTF-8");
        assertNotNull(body);
        assertThat(body, containsString("<?xml version=\"1.0\" encoding=\"UTF-8\"?>"));
        assertThat(body, containsString("<pallet>"));
        assertThat(body, containsString("<bag>droppy one</bag>"));
        assertThat(body, containsString("</pallet>"));

        dropUnit.assertNotFound(0);
    }

    @Test
    public void shouldTestDefaultConfigurationEndpointOneWithParameters() throws Exception {
        final String url = "default/path/one?parameter=value";
        // setup dropunit endpoint
        ClientDropUnit dropUnit = new ClientDropUnit(DROP_UNIT_HOST).cleanup();

        // invoke message on engine-under-test to use dropunit endpoint
        HttpResponse response = httpClient.invokeHttpGet(url);

        // assert message from engine-under-test
        assertEquals(200, response.getStatusLine().getStatusCode(), url);
        String body = EntityUtils.toString(response.getEntity(), "UTF-8");
        assertNotNull(body);
        assertThat(body, containsString("<?xml version=\"1.0\" encoding=\"UTF-8\"?>"));
        assertThat(body, containsString("<pallet>"));
        assertThat(body, containsString("<bag>droppy one</bag>"));
        assertThat(body, containsString("</pallet>"));

        dropUnit.assertNotFound(0);
    }

    @Test
    public void shouldTestDefaultConfigurationEndpointTwo() throws Exception {
        final String url = "default/path/two";
        // setup dropunit endpoint
        ClientDropUnit dropUnit = new ClientDropUnit(DROP_UNIT_HOST).cleanup();

        // invoke message on engine-under-test to use dropunit endpoint
        HttpResponse response = httpClient.invokeHttpGet(url);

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
    public void shouldTestDefaultConfigurationEndpointThree() throws Exception {
        final String url = "default/path/three";
        // setup dropunit endpoint
        ClientDropUnit dropUnit = new ClientDropUnit(DROP_UNIT_HOST).cleanup();

        // invoke message on engine-under-test to use dropunit endpoint
        HttpResponse response = httpClient.invokeHttpGet(url);

        // assert message from engine-under-test
        assertEquals(200, response.getStatusLine().getStatusCode(), url);
        String body = EntityUtils.toString(response.getEntity(), "UTF-8");
        assertNotNull(body);
        assertThat(body, containsString("\"pallet\""));
        assertThat(body, containsString("\"bag\""));
        assertThat(body, containsString("\"droppy three\""));

        dropUnit.assertNotFound(0);
    }

    @Test
    public void shouldTestDefaultConfigurationEndpointFour() throws Exception {
        final String url = "default/path/four";
        // setup dropunit endpoint
        ClientDropUnit dropUnit = new ClientDropUnit(DROP_UNIT_HOST).cleanup();

        // invoke message on engine-under-test to use dropunit endpoint
        HttpResponse response = httpClient.invokeHttpGet(url);

        // assert message from engine-under-test
        assertEquals(404, response.getStatusLine().getStatusCode(), url);

        dropUnit.assertNotFound(0);
    }

    @Test
    public void shouldTestWithHeaders() throws Exception {
        final String url = "default/path/and/headers";
        // setup dropunit endpoint
        ClientDropUnit dropUnit = new ClientDropUnit(DROP_UNIT_HOST).cleanup();
        Header[] headers = new Header[]{
                new BasicHeader("User-Agent", "DROP-UNIT"),
                new BasicHeader("Authorization", "xx-xx-xx")
        };

        // invoke message on engine-under-test to use dropunit endpoint
        HttpResponse response = httpClient.invokeHttpGet(url, headers);

        // assert message from engine-under-test
        assertEquals(302, response.getStatusLine().getStatusCode(), url);
        String body = EntityUtils.toString(response.getEntity(), "UTF-8");
        assertNotNull(body);
        assertThat(body, containsString(""));

        dropUnit.assertNotFound(0);
    }


    @Test
    public void shouldTestDynamicConfigurationEndpointFive() throws Exception {
        final String url = "dynamic/path/five?param=value";
        // setup dropunit endpoint
        ClientDropUnit dropUnit = new ClientDropUnit(DROP_UNIT_HOST).cleanup()
                .withGet("/dynamic/path/five?")
                .withResponseOk(APPLICATION_JSON.toString(), "{}")
                .drop();

        // invoke message on engine-under-test to use dropunit endpoint
        HttpResponse response = httpClient.invokeHttpGet(url);

        // assert message from engine-under-test
        assertEquals(200, response.getStatusLine().getStatusCode(), url);

        dropUnit.assertNotFound(0);
    }

}