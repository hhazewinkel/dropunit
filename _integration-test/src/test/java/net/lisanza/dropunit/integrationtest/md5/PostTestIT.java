package net.lisanza.dropunit.integrationtest.md5;

import net.lisanza.dropunit.client.ClientDropUnit;
import net.lisanza.dropunit.integrationtest.BaseRequest;
import org.apache.http.HttpResponse;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.util.EntityUtils;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.net.SocketTimeoutException;

import static net.lisanza.dropunit.server.utils.FileUtils.readFromFile;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.util.MimeTypeUtils.APPLICATION_XML;

public class PostTestIT extends BaseRequest {

    @Test
    public void shouldTestWithPath() throws Exception {
        final String url = "test-post/with/path";
        // setup dropunit endpoint
        ClientDropUnit dropUnit = new ClientDropUnit(DROP_UNIT_HOST).cleanup()
                .withPost(url)
                .withRequestPatternsFromFile(APPLICATION_XML.toString(), REQUEST_FILE)
                .withResponseOkFromFile(APPLICATION_XML.toString(), RESPONSE_FILE)
                .drop();

        // invoke message on engine-under-test to use dropunit endpoint
        HttpResponse response = httpClient.invokeHttpPost(url,
                APPLICATION_XML.toString(), new File(REQUEST_FILE));

        // assert message from engine-under-test
        assertEquals(200, response.getStatusLine().getStatusCode(), url);
        String body = EntityUtils.toString(response.getEntity(), "UTF-8");
        assertNotNull(body);
        assertThat(body, containsString(readFromFile(RESPONSE_FILE)));

        dropUnit.assertCountRecievedRequests(1);
        dropUnit.assertReceivedFromFile(1, REQUEST_FILE);
        dropUnit.assertNotFound(0);
    }

    @Test
    public void shouldTestWithQueryString() throws Exception {
        final String url = "test-post/with/path?and=variables";
        // setup dropunit endpoint
        ClientDropUnit dropUnit = new ClientDropUnit(DROP_UNIT_HOST).cleanup()
                .withPost(url)
                .withRequestPatternsFromFile(APPLICATION_XML.toString(), REQUEST_FILE)
                .withResponseOkFromFile(APPLICATION_XML.toString(), RESPONSE_FILE)
                .drop();

        // invoke message on engine-under-test to use dropunit endpoint
        HttpResponse response = httpClient.invokeHttpPost(url, APPLICATION_XML.toString(), new File(REQUEST_FILE));

        // assert message from engine-under-test
        assertEquals(200, response.getStatusLine().getStatusCode(), url);
        String body = EntityUtils.toString(response.getEntity(), "UTF-8");
        assertNotNull(body);
        assertThat(body, containsString(readFromFile(RESPONSE_FILE)));

        dropUnit.assertCountRecievedRequests(1);
        dropUnit.assertReceivedFromFile(1, REQUEST_FILE);
        dropUnit.assertNotFound(0);
    }

    @Test
    public void shouldTestWithException() throws Exception {
        final String url = "test-post-exception";
        // setup dropunit endpoint
        ClientDropUnit dropUnit = new ClientDropUnit(DROP_UNIT_HOST).cleanup()
                .withPost(url)
                .withRequestPatternsFromFile(APPLICATION_XML.toString(), REQUEST_FILE)
                .withResponseBadRequest(APPLICATION_XML.toString(), "")
                .drop();

        // invoke message on engine-under-test to use dropunit endpoint
        HttpResponse response = httpClient.invokeHttpPost(url,
                APPLICATION_XML.toString(), new File(REQUEST_FILE));

        // assert message from engine-under-test
        assertEquals(400, response.getStatusLine().getStatusCode(), url);

        dropUnit.assertCountRecievedRequests(1);
        dropUnit.assertReceivedFromFile(1, REQUEST_FILE);
        dropUnit.assertNotFound(0);
    }

    @Test
    public void shouldTestWithConnectionTimeout() throws Exception {
        final String url = "test-post";
        // setup dropunit endpoint
        ClientDropUnit dropUnit = new ClientDropUnit(DROP_UNIT_HOST).cleanup()
                .withPost(url)
                .withRequestPatternsFromFile(APPLICATION_XML.toString(), REQUEST_FILE)
                .withResponseOkFromFile(APPLICATION_XML.toString(), RESPONSE_FILE)
                .withResponseDelay(20000)
                .drop();

        // invoke message on engine-under-test to use dropunit endpoint
        // and assert message from engine-under-test
        assertThrows(SocketTimeoutException.class, () ->
            httpClient.invokeHttpPost(url,
                    APPLICATION_XML.toString(), new File(REQUEST_FILE),
                    RequestConfig.custom()
                            .setConnectionRequestTimeout(1000)
                            .setConnectTimeout(1000)
                            .setSocketTimeout(1000)
                            .build()),
                "timeout not exceeded");

        dropUnit.assertCountRecievedRequests(1);
        dropUnit.assertReceivedFromFile(1, REQUEST_FILE);
        dropUnit.assertNotFound(0);
    }

    @Test
    public void shouldTestWithHeaders() throws Exception {
        final String url = "test-post/with/path";
        // setup dropunit endpoint
        ClientDropUnit dropUnit = new ClientDropUnit(DROP_UNIT_HOST).cleanup()
                .withPost(url)
                .withHeader("Connection", "Keep-Alive")
                .withRequestPatternsFromFile(APPLICATION_XML.toString(), REQUEST_FILE)
                .withResponseOkFromFile(APPLICATION_XML.toString(), RESPONSE_FILE)
                .drop();

        // invoke message on engine-under-test to use dropunit endpoint
        HttpResponse response = httpClient.invokeHttpPost(url,
                APPLICATION_XML.toString(), new File(REQUEST_FILE));

        // assert message from engine-under-test
        assertEquals(200, response.getStatusLine().getStatusCode(), url);
        String body = EntityUtils.toString(response.getEntity(), "UTF-8");
        assertNotNull(body);
        assertThat(body, containsString(readFromFile(RESPONSE_FILE)));

        dropUnit.assertCountRecievedRequests(1);
        dropUnit.assertReceivedFromFile(1, REQUEST_FILE);
        dropUnit.assertNotFound(0);
    }

    @Test
    public void shouldFailWithHeaders() throws Exception {
        final String url = "test-post/with/path";
        // setup dropunit endpoint
        ClientDropUnit dropUnit = new ClientDropUnit(DROP_UNIT_HOST).cleanup()
                .withPost(url)
                .withHeader("Authorization", "<api-key>")
                .withHeader("Connection", "Keep-Alive")
                .withRequestPatternsFromFile(APPLICATION_XML.toString(), REQUEST_FILE)
                .withResponseOkFromFile(APPLICATION_XML.toString(), RESPONSE_FILE)
                .drop();

        // invoke message on engine-under-test to use dropunit endpoint
        HttpResponse response = httpClient.invokeHttpPost(url,
                APPLICATION_XML.toString(), new File(REQUEST_FILE));

        // assert message from engine-under-test
        assertEquals(404, response.getStatusLine().getStatusCode(), url);

        dropUnit.assertCountRecievedRequests(0);
        dropUnit.assertNotFound(1);

    }
}