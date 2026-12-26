package net.lisanza.dropunit.server.services;

import jakarta.validation.ValidationException;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import net.lisanza.dropunit.server.services.data.ReceivedRequest;
import net.lisanza.dropunit.server.services.exceptions.DropUnitBadRequest;
import net.lisanza.dropunit.server.services.exceptions.DropUnitNotFound;
import net.lisanza.dropunit.server.services.registrations.DynamicEndpointRegistrations;
import net.lisanza.dropunit.server.services.registrations.EndpointRegistrationList;
import net.lisanza.dropunit.server.services.registrations.NotFoundEndpointRegistrations;
import net.lisanza.dropunit.server.services.registrations.StaticEndpointRegistrations;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import static org.apache.commons.lang3.StringUtils.isEmpty;

@Slf4j
@Service
public class EndpointLookupService {

    private final StaticEndpointRegistrations staticEndpointRegistrations;
    private final DynamicEndpointRegistrations dynamicEndpointRegistrations;
    private final NotFoundEndpointRegistrations notFoundEndpointRegistrations;
    private final EndpointValidator validator = new EndpointValidator();

    public EndpointLookupService(final StaticEndpointRegistrations staticEndpointRegistrations,
                                 final DynamicEndpointRegistrations dynamicEndpointRegistrations,
                                 final NotFoundEndpointRegistrations notFoundEndpointRegistrations) {
        this.staticEndpointRegistrations = staticEndpointRegistrations;
        this.dynamicEndpointRegistrations = dynamicEndpointRegistrations;
        this.notFoundEndpointRegistrations = notFoundEndpointRegistrations;
    }

    public DropUnitEndpoint lookupEndpoint(ReceivedRequest receivedRequest) {
        checkReceivedEndpoint(receivedRequest);
        for (DropUnitEndpoint endpoint : lookupEndpoints(receivedRequest.getUrl(), receivedRequest.getMethod())) {
            try {
                // validate if this is the request endpoint to be used
                validator.validate(endpoint, receivedRequest);
                // request received
                endpoint.addReceived(receivedRequest);
                log.debug(endpoint.requestInfoString());
                // Response build up
                return endpoint;
            } catch (ValidationException e) {
                log.debug("{}\n{}\n{}", e.getMessage(),
                        endpoint.requestInfoString(),
                        receivedRequest.getBody());
            }
        }
        log.warn("missing registration: {}", receivedRequest);
        notFoundEndpointRegistrations.add(receivedRequest);
        throw new DropUnitNotFound("missing registration: " + receivedRequest.getUrl());
    }

    private void checkReceivedEndpoint(ReceivedRequest receivedRequest) {
        if (receivedRequest == null) {
            log.warn("'receivedRequest' is missing!");
            throw new DropUnitBadRequest("'receivedRequest' is missing!");
        }
        if (isEmpty(receivedRequest.getUrl())) {
            log.warn("'url' is missing!");
            throw new DropUnitBadRequest("'url' is missing!");
        }
        if (isEmpty(receivedRequest.getMethod())) {
            log.warn("'method' is missing!");
            throw new DropUnitBadRequest("'method' is missing!");
        }
    }

    public List<DropUnitEndpoint> lookupEndpoints(String url, String method) {
        List<DropUnitEndpoint> dynamicRegistrations = findByUrlAndMethod(url, method,
                dynamicEndpointRegistrations.getRegistrations());
        Collections.sort(dynamicRegistrations);
        if (0 < dynamicRegistrations.size()) {
            log.info("found {} dynamic registrations", dynamicRegistrations.size());
            return dynamicRegistrations;
        }
        List<DropUnitEndpoint> staticRegistrations = findByUrlAndMethod(url, method,
                staticEndpointRegistrations.getRegistrations());
        Collections.sort(staticRegistrations);
        log.info("found {} static registrations", staticRegistrations.size());
        return staticRegistrations;
    }

    public List<DropUnitEndpoint> findByUrlAndMethod(String url, String method, EndpointRegistrationList endpoints) {
        List<DropUnitEndpoint> subListByMethod = findByMethod(method, endpoints);
        log.info("findByUrlAndMethod (by method): {}", subListByMethod.size());
        List<DropUnitEndpoint> subList = findByUrl(url, subListByMethod);
        log.info("findByUrlAndMethod: {}", subList.size());
        return subList;
    }

    public List<DropUnitEndpoint> findByMethod(String method, Collection<DropUnitEndpoint> endpoints) {
        List<DropUnitEndpoint> subList = new ArrayList<>();
        for (DropUnitEndpoint endpoint : endpoints) {
            log.debug("findByMethod({}) <> {} (url: {})", method, endpoint.getMethod(), endpoint.getUrl());
            if (matchesMethod(method, endpoint.getMethod())) {
                subList.add(endpoint);
            }
        }
        log.info("findByMethod: {}", subList.size());
        return subList;
    }

    public List<DropUnitEndpoint> findByUrl(String url, Collection<DropUnitEndpoint> endpoints) {
        List<DropUnitEndpoint> subList = new ArrayList<>();
        for (DropUnitEndpoint endpoint : endpoints) {
            log.debug("findByUrl({}) <> {}", url, endpoint.getUrl());
            if (matchesUrl(url, endpoint)) {
                subList.add(endpoint);
            }
        }
        log.info("findByUrl: {}", subList.size());
        return subList;
    }

    private boolean matchesUrl(String requestUrl, DropUnitEndpoint endpointUrl) {
        return matchesUrl(new DropUnitUrl(requestUrl), endpointUrl);
    }

    private boolean matchesUrl(DropUnitUrl requestUrl, DropUnitEndpoint endpointUrl) {
       if (requestUrl.getPath().equals(endpointUrl.getUrl())) {
            log.debug("endpoint full {} equals {} ", requestUrl, endpointUrl.getUrl());
            return true;
        }
        return false;
    }

    private boolean matchesMethod(String method, String endpointMethod) {
        return method.equals(endpointMethod);
    }

    @Getter
    @Setter
    private static class DropUnitUrl {
        private String url;
        private final String path;
        private final String query;
        private final boolean hasQuerySign;

        public DropUnitUrl(final String url) {
            this.url = url;
            if (url.contains("?")) {
                path = url.substring(0, url.indexOf('?'));
                query = url.substring(url.indexOf('?') + 1);
                hasQuerySign = true;
            } else {
                path = url;
                query = "";
                hasQuerySign = false;
            }
        }

        public String toString() {
            return url;
        }

        protected boolean hasQuerySign() {
            return hasQuerySign;
        }
    }
}
