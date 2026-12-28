package net.lisanza.dropunit.server.services;

import net.lisanza.dropunit.server.services.data.ReceivedRequest;
import net.lisanza.dropunit.server.services.exceptions.DropUnitBadRequest;
import net.lisanza.dropunit.server.services.registrations.DynamicEndpointRegistrations;
import net.lisanza.dropunit.server.services.registrations.NotFoundEndpointRegistrations;
import net.lisanza.dropunit.server.services.registrations.StaticEndpointRegistrations;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collection;
import java.util.UUID;

public class EndpointRegistrationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(EndpointRegistrationService.class);

    private final StaticEndpointRegistrations staticEndpointRegistrations;
    private final DynamicEndpointRegistrations dynamicEndpointRegistrations;
    private final NotFoundEndpointRegistrations notFoundEndpointRegistrations;

    public EndpointRegistrationService(final StaticEndpointRegistrations staticEndpointRegistrations,
                                       final DynamicEndpointRegistrations dynamicEndpointRegistrations,
                                       final NotFoundEndpointRegistrations notFoundEndpointRegistrations) {
        this.staticEndpointRegistrations = staticEndpointRegistrations;
        this.dynamicEndpointRegistrations = dynamicEndpointRegistrations;
        this.notFoundEndpointRegistrations = notFoundEndpointRegistrations;
    }

    // getAll

    public Collection<DropUnitEndpoint> getDynamicEndpointRegistrations() {
        return dynamicEndpointRegistrations.getRegistrations();
    }

    public Collection<DropUnitEndpoint> getStaticEndpointRegistrations() {
        return staticEndpointRegistrations.getRegistrations();
    }

    public Collection<ReceivedRequest> getAllNotFound() {
        return notFoundEndpointRegistrations.getRegistrations();
    }

    public String dropDynamic() {
        StringBuilder stringBuilder = new StringBuilder();
        infoLoadedEndpoints(stringBuilder.append("endpoints: "));
        dynamicEndpointRegistrations.getRegistrations().clear();
        notFoundEndpointRegistrations.getRegistrations().clear();
        infoLoadedEndpoints(stringBuilder.append(" -> after: "));
        return stringBuilder.toString();
    }

    public String registerDynamic(DropUnitEndpoint endpoint) {
        LOGGER.debug("registrations before {}", dynamicEndpointRegistrations.getRegistrations().size());
        String dropId = UUID.randomUUID().toString();
        endpoint.setId(dropId);
        LOGGER.debug("register {} - {}", dropId, endpoint);
        dynamicEndpointRegistrations.getRegistrations().add(endpoint);
        LOGGER.debug("registrations after {}", dynamicEndpointRegistrations.getRegistrations().size());
        return dropId;
    }

    public DropUnitEndpoint deregister(String dropId) {
        LOGGER.debug("registrations before {}", dynamicEndpointRegistrations.getRegistrations().size());
        for (DropUnitEndpoint registration: dynamicEndpointRegistrations.getRegistrations()) {
            if ((registration.getId() != null) && (registration.getId().equals(dropId))) {
                dynamicEndpointRegistrations.getRegistrations().remove(registration);
                LOGGER.debug("registrations after {}", dynamicEndpointRegistrations.getRegistrations().size());
                return registration;
            }
        }
        LOGGER.debug("registrations after {}", dynamicEndpointRegistrations.getRegistrations().size());
        return null;
    }

    public String registerRequest(String dropId, DropUnitEndpointRequest patterns) {
        DropUnitEndpoint endpoint = lookupEndpoint(dropId);
        if (endpoint == null) {
            return "no registration found";
        }
        endpoint.setRequest(patterns);
        return "OK";
    }

    public String registerResponse(String dropId, DropUnitEndpointResponse response) {
        DropUnitEndpoint endpoint = lookupEndpoint(dropId);
        if (endpoint == null) {
            return "no registration found";
        }
        if (endpoint.getResponse() == null) {
            return "no regisered response found";
        }
        endpoint.getResponse().setContentType(response.getContentType());
        endpoint.getResponse().setBody(response.getBody());
        return "OK";
    }

    public DropUnitEndpoint lookupEndpoint(String dropId) {
        return dynamicEndpointRegistrations.getRegistrations().findById(dropId);
    }

    public void registerNotFound(ReceivedRequest notFoundRequest) {
        if (notFoundRequest == null) {
            LOGGER.warn("'request' is missing!");
            throw new DropUnitBadRequest("'request' is missing!");
        }
        notFoundEndpointRegistrations.add(notFoundRequest);
    }

    // Utils

    public StringBuilder infoLoadedEndpoints(StringBuilder stringBuilder) {
        stringBuilder.append("staticRegistrations ").append(dynamicEndpointRegistrations.getRegistrations().size())
                .append(" dynamicRegistrations ").append(staticEndpointRegistrations.getRegistrations().size())
                .append(" not found ").append(notFoundEndpointRegistrations.getRegistrations().size());
        return stringBuilder;
    }
}
