package net.lisanza.dropunit.integrationtest.patterns;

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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.util.MimeTypeUtils.APPLICATION_XML;

public class PatchTestIT extends BaseRequest {

    @Test
    public void shouldTestWithPath() throws Exception {
        final String url = "/dynamic/with/path/to/patch";
        // setup dropunit endpoint
        ClientDropUnit dropUnit = new ClientDropUnit(DROP_UNIT_HOST).cleanup()
                .withPatch(url)
                .withRequestPattern(APPLICATION_XML.toString(), "<bag>droppy</bag>")
                .withResponseOkFromFile(APPLICATION_XML.toString(), RESPONSE_FILE)
                .drop();

        // invoke message on engine-under-test to use dropunit endpoint
        HttpResponse response = httpClient.invokeHttpPatch(url,
                APPLICATION_XML.toString(), new File(REQUEST_FILE));

        // assert message from engine-under-test
        assertEquals(200, response.getStatusLine().getStatusCode(), url);
        String body = EntityUtils.toString(response.getEntity(), "UTF-8");
        assertNotNull(body);
        assertThat(body, containsString(readFromFile(RESPONSE_FILE)));

        dropUnit.assertCountRecievedRequests(1);
        dropUnit.assertNotFound(0);
    }


    @Test
    public void shouldTestWithPathAndNoContent() throws Exception {
        final String url = "/dynamic/with/path/to/patch";
        // setup dropunit endpoint
        ClientDropUnit dropUnit = new ClientDropUnit(DROP_UNIT_HOST).cleanup()
                .withPatch("/dynamic/with/path/to/patch")
                .withRequestPattern(APPLICATION_XML.toString(), "<bag>droppy</bag>")
                .withResponseNoContent()
                .drop();

        // invoke message on engine-under-test to use dropunit endpoint
        HttpResponse response = httpClient.invokeHttpPatch(url,
                APPLICATION_XML.toString(), new File(REQUEST_FILE));

        // assert message from engine-under-test
        assertEquals(204, response.getStatusLine().getStatusCode(), url);
        assertNull(response.getEntity());

        dropUnit.assertCountRecievedRequests(1);
        dropUnit.assertNotFound(0);
    }

    @Test
    public void shouldTestWithQueryString() throws Exception {
        final String url = "/dynamic/with/path/to/patch?and=variables";
        // setup dropunit endpoint
        ClientDropUnit dropUnit = new ClientDropUnit(DROP_UNIT_HOST).cleanup()
                .withPatch(url)
                .withRequestPattern(APPLICATION_XML.toString(), "<bag>droppy</bag>")
                .withResponseOkFromFile(APPLICATION_XML.toString(), RESPONSE_FILE)
                .drop();

        // invoke message on engine-under-test to use dropunit endpoint
        HttpResponse response = httpClient.invokeHttpPatch(url, APPLICATION_XML.toString(), new File(REQUEST_FILE));

        // assert message from engine-under-test
        assertEquals(200, response.getStatusLine().getStatusCode(), url);
        String body = EntityUtils.toString(response.getEntity(), "UTF-8");
        assertNotNull(body);
        assertThat(body, containsString(readFromFile(RESPONSE_FILE)));

        dropUnit.assertCountRecievedRequests(1);
        dropUnit.assertNotFound(0);
    }

    @Test
    public void shouldTestWithException() throws Exception {
        final String url = "/dynamic/with/path/to/patch/with/exception";
        // setup dropunit endpoint
        ClientDropUnit dropUnit = new ClientDropUnit(DROP_UNIT_HOST).cleanup()
                .withPatch(url)
                .withRequestPattern(APPLICATION_XML.toString(), "<bag>droppy</bag>")
                .withResponseBadRequest(APPLICATION_XML.toString(), "")
                .drop();

        // invoke message on engine-under-test to use dropunit endpoint
        HttpResponse response = httpClient.invokeHttpPatch(url, APPLICATION_XML.toString(), new File(REQUEST_FILE));

        // assert message from engine-under-test
        assertEquals(400, response.getStatusLine().getStatusCode(), url);

        dropUnit.assertCountRecievedRequests(1);
        dropUnit.assertNotFound(0);
    }

    @Test
    public void shouldTestWithConnectionTimeout() throws Exception {
        final String url = "/dynamic/with/path/to/patch/and/timeout";
        // setup dropunit endpoint
        ClientDropUnit dropUnit = new ClientDropUnit(DROP_UNIT_HOST).cleanup()
                .withPatch(url)
                .withRequestPattern(APPLICATION_XML.toString(), "<bag>droppy</bag>")
                .withResponseOkFromFile(APPLICATION_XML.toString(), RESPONSE_FILE)
                .withResponseDelay(20000)
                .drop();

        // invoke message on engine-under-test to use dropunit endpoint
        // and assert message from engine-under-test
        assertThrows(SocketTimeoutException.class, () ->
                        httpClient.invokeHttpPatch(url,
                                APPLICATION_XML.toString(), new File(REQUEST_FILE),
                                RequestConfig.custom()
                                        .setConnectionRequestTimeout(1000)
                                        .setConnectTimeout(1000)
                                        .setSocketTimeout(1000)
                                        .build()),
                "timeout not exceeded: " + url);

        dropUnit.assertCountRecievedRequests(1);
        dropUnit.assertNotFound(0);
    }

    @Test
    public void shouldTestWithHeaders() throws Exception {
        final String url = "/dynamic/with/path/to/patch/with/headers";
        // setup dropunit endpoint
        ClientDropUnit dropUnit = new ClientDropUnit(DROP_UNIT_HOST).cleanup()
                .withPatch(url)
                .withHeader("Connection", "Keep-Alive")
                .withRequestPattern(APPLICATION_XML.toString(), "<bag>droppy</bag>")
                .withResponseOkFromFile(APPLICATION_XML.toString(), RESPONSE_FILE)
                .drop();

        // invoke message on engine-under-test to use dropunit endpoint
        HttpResponse response = httpClient.invokeHttpPatch(url,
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
    public void shouldTestWithHeadersAndNoContent() throws Exception {
        final String url = "/dynamic/with/path/to/patch/with/headers";
        // setup dropunit endpoint
        ClientDropUnit dropUnit = new ClientDropUnit(DROP_UNIT_HOST).cleanup()
                .withPatch(url)
                .withHeader("Connection", "Keep-Alive")
                .withRequestPattern(APPLICATION_XML.toString(), "<bag>droppy</bag>")
                .withResponseNoContent()
                .drop();

        // invoke message on engine-under-test to use dropunit endpoint
        HttpResponse response = httpClient.invokeHttpPatch(url,
                APPLICATION_XML.toString(), new File(REQUEST_FILE));

        // assert message from engine-under-test
        assertEquals(204, response.getStatusLine().getStatusCode(), url);
        assertNull(response.getEntity());

        dropUnit.assertCountRecievedRequests(1);
        dropUnit.assertReceivedFromFile(1, REQUEST_FILE);
        dropUnit.assertNotFound(0);
    }

    @Test
    public void shouldFailWithHeaders() throws Exception {
        final String url  = "/dynamic/with/path/to/patch/and/fails";
        // setup dropunit endpoint
        ClientDropUnit dropUnit = new ClientDropUnit(DROP_UNIT_HOST).cleanup()
                .withPatch(url)
                .withHeader("Authorization", "<api-key>")
                .withHeader("Connection", "Keep-Alive")
                .withRequestPattern(APPLICATION_XML.toString(), "<bag>droppy</bag>")
                .withResponseOkFromFile(APPLICATION_XML.toString(), RESPONSE_FILE)
                .drop();

        // invoke message on engine-under-test to use dropunit endpoint
        HttpResponse response = httpClient.invokeHttpPatch(url,
                APPLICATION_XML.toString(), new File(REQUEST_FILE));

        // assert message from engine-under-test
        assertEquals(404, response.getStatusLine().getStatusCode(), url);

        dropUnit.assertCountRecievedRequests(0);
        dropUnit.assertNotFound(1);
    }

    @Test
    public void shouldTestMultipleWithSamePath() throws Exception {
        final String url = "/dynamic/with/path/to/patch";
        String data1 = "<bag>droppy</bag>";
        String data2 = "<bag>candy</bag>";
        String requestBody1 = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<request>" + data1 + "</request>";
        String responseBody1 = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<response>" + data1 + "</response>";
        String requestBody2 = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<request>" + data2 + "</request>";
        String responseBody2 = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<response>" + data2 + "</response>";

        // setup dropunit endpoint
        ClientDropUnit dropUnit1 = new ClientDropUnit(DROP_UNIT_HOST).cleanup()
                .withPatch(url)
                .withRequestPattern(APPLICATION_XML.toString(), data1)
                .withResponseOk(APPLICATION_XML.toString(), responseBody1)
                .drop();

        // setup dropunit endpoint
        ClientDropUnit dropUnit2 = new ClientDropUnit(DROP_UNIT_HOST)
                .withPatch(url)
                .withRequestPattern(APPLICATION_XML.toString(), data2)
                .withResponseOk(APPLICATION_XML.toString(), responseBody2)
                .drop();

        // invoke message on engine-under-test to use dropunit endpoint
        HttpResponse response1 = httpClient.invokeHttpPatch(url,
                APPLICATION_XML.toString(), requestBody1);

        // assert message from engine-under-test
        assertEquals(200, response1.getStatusLine().getStatusCode(), url);
        String body1 = EntityUtils.toString(response1.getEntity(), "UTF-8");
        assertNotNull(body1);
        assertThat(body1, containsString(responseBody1));

        // invoke message on engine-under-test to use dropunit endpoint
        HttpResponse response2 = httpClient.invokeHttpPatch(url,
                APPLICATION_XML.toString(), requestBody2);

        // assert message from engine-under-test
        assertEquals(200, response2.getStatusLine().getStatusCode(), url);
        String body2 = EntityUtils.toString(response2.getEntity(), "UTF-8");
        assertNotNull(body2);
        assertThat(body2, containsString(responseBody2));

        dropUnit1.assertCountRecievedRequests(1);
        dropUnit1.assertNotFound(0);

        dropUnit2.assertCountRecievedRequests(1);
        dropUnit2.assertNotFound(0);
    }

}