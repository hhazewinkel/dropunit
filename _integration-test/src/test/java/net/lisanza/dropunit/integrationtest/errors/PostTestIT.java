package net.lisanza.dropunit.integrationtest.errors;

import net.lisanza.dropunit.client.ClientDropUnit;
import net.lisanza.dropunit.integrationtest.BaseRequest;
import org.apache.http.HttpResponse;
import org.junit.jupiter.api.Test;

import java.io.File;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.util.MimeTypeUtils.APPLICATION_XML;

public class PostTestIT extends BaseRequest {

    @Test
    public void shouldTestWithNotFound() throws Exception {
        final String url = "test-get/with/path/that/is/not/found";
        // setup dropunit endpoint
        ClientDropUnit dropUnit = new ClientDropUnit(DROP_UNIT_HOST).cleanup()
                .withPost("test-get/with/path")
                .withRequestBodyFromFile(APPLICATION_XML.toString(), REQUEST_FILE)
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