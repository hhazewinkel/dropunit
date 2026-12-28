package net.lisanza.dropunit.integrationtest.defaultEndpoints;

import net.lisanza.dropunit.client.ClientDropUnit;
import net.lisanza.dropunit.integrationtest.BaseRequest;
import org.apache.http.client.config.RequestConfig;
import org.junit.jupiter.api.Test;

import java.net.SocketTimeoutException;

import static org.junit.jupiter.api.Assertions.assertThrows;

public class TimedOutGetTestITslow extends BaseRequest {

    @Test
    public void shouldTestDefaultConfigurationEndpointSix() throws Exception {
        final String url = "default/path/six";
        // setup dropunit endpoint
        ClientDropUnit dropUnit = new ClientDropUnit(DROP_UNIT_HOST).cleanup();

        // invoke message on engine-under-test to use dropunit endpoint
        assertThrows(SocketTimeoutException.class, () ->
                        httpClient.invokeHttpGet(url,
                                RequestConfig.custom()
                                        .setConnectionRequestTimeout(10000)
                                        .setConnectTimeout(10000)
                                        .setSocketTimeout(10000)
                                        .build()),
                "Expected socket timeout: " + url);

        dropUnit.assertNotFound(0);
    }

}