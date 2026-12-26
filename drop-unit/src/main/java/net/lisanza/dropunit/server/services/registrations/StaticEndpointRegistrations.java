package net.lisanza.dropunit.server.services.registrations;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.lisanza.dropunit.server.config.EndpointDocument;
import net.lisanza.dropunit.server.config.EndpointsConfiguration;
import net.lisanza.dropunit.server.rest.dto.DropUnitHeaderDto;
import net.lisanza.dropunit.server.services.DropUnitEndpoint;
import net.lisanza.dropunit.server.services.DropUnitEndpointResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.apache.commons.lang3.StringUtils.isNotEmpty;

@Getter
@Slf4j
@Component
public class StaticEndpointRegistrations {

    private final EndpointRegistrationList registrations =
            new EndpointRegistrationList();

    public StaticEndpointRegistrations(EndpointsConfiguration config) {
        log.info("Initializing static endpoints");
        if (config.getEndpoints() != null) {
            for (EndpointDocument endpointDocument : config.getEndpoints()) {
                configEndpoint(endpointDocument);
            }
        }
        log.info("DropUnit endpoint initialization completed");
    }

    private void configEndpoint(EndpointDocument endpointDocument) {
        try {
            DropUnitEndpointResponse response = new DropUnitEndpointResponse()
                    .withCode(endpointDocument.getResponseCode())
                    .withHeaders(endpointDocument.getResponseHeaders())
                    .withContentType(endpointDocument.getResponseContentType())
                    .withBody("");
            if (isNotEmpty(endpointDocument.getResponseBodyFileName())) {
                response.withBody(
                        readFromFile(endpointDocument.getResponseBodyFileName()));
            }
            log.debug("response: {}", response);
            registerStatic(new DropUnitEndpoint()
                    .withUrl(endpointDocument.getPath())
                    .withMethod(endpointDocument.getMethod())
                    .withParameters(endpointDocument.getParameters())
                    .withHeaders(toListOfHeaderDto(endpointDocument.getHeaders()))
                    .withDelay(endpointDocument.getDelay())
                    .withRequest(endpointDocument.getRequest())
                    .withResponse(response));
        } catch (NullPointerException e) {
            log.error("Cannot load endpoint: {} / {}",
                    endpointDocument.getPath(),
                    endpointDocument.getMethod(),
                    e);
            return;
        } catch (IOException e) {
            log.error("Cannot read endpoint {} / {} response body filename: {}",
                    endpointDocument.getPath(),
                    endpointDocument.getMethod(),
                    endpointDocument.getResponseBodyFileName(),
                    e);
            return;
        }
        log.info("endpoints loaded: {}", endpointDocument);
    }


    public String registerStatic(DropUnitEndpoint endpoint) {
        log.debug("default before {}", registrations.size());
        String dropId = UUID.randomUUID().toString();
        endpoint.setId(dropId);
        log.debug("register default {} - {}", dropId, endpoint);
        registrations.add(endpoint);
        log.debug("defaults after {}", registrations.size());
        return dropId;
    }

    private List<DropUnitHeaderDto> toListOfHeaderDto(
            Map<String, String> hdrs) {
        List<DropUnitHeaderDto> result = new ArrayList<>();
        if (hdrs != null) {
            hdrs.forEach((key, value) ->
                    result.add(new DropUnitHeaderDto(key, value)));
        }
        return result;
    }

    private String readFromFile(String filename) throws IOException {
        return Files.readString(
                Path.of(filename),
                StandardCharsets.UTF_8);
    }
}