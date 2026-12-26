package net.lisanza.dropunit.server.services;

import lombok.extern.slf4j.Slf4j;
import net.lisanza.dropunit.server.services.data.ReceivedRequest;
import net.lisanza.dropunit.server.services.exceptions.DropUnitBadRequest;
import net.lisanza.dropunit.server.services.registrations.DynamicEndpointRegistrations;
import net.lisanza.dropunit.server.services.registrations.EndpointRegistrationList;
import net.lisanza.dropunit.server.services.registrations.NotFoundEndpointRegistrations;
import net.lisanza.dropunit.server.services.registrations.StaticEndpointRegistrations;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class EndpointRegistrationService {

    private final StaticEndpointRegistrations staticEndpointRegistrations;
    private final DynamicEndpointRegistrations dynamicEndpointRegistrations;
    private final NotFoundEndpointRegistrations notFoundEndpointRegistrations;
    private final EndpointValidator validator = new EndpointValidator();

    public EndpointRegistrationService(final StaticEndpointRegistrations staticEndpointRegistrations,
                                       final DynamicEndpointRegistrations dynamicEndpointRegistrations,
                                       final NotFoundEndpointRegistrations notFoundEndpointRegistrations) {
        this.staticEndpointRegistrations = staticEndpointRegistrations;
        this.dynamicEndpointRegistrations = dynamicEndpointRegistrations;
        this.notFoundEndpointRegistrations = notFoundEndpointRegistrations;
    }

    // GetAll

    public EndpointRegistrationList getDynamicRegistrations() {
        return dynamicEndpointRegistrations.getRegistrations();
    }

    public EndpointRegistrationList getStaticRegistrations() {
        return staticEndpointRegistrations.getRegistrations();
    }

    public List<ReceivedRequest> getNotFoundRegistrations() {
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
        log.debug("registrations before {}", dynamicEndpointRegistrations.getRegistrations().size());
        String dropId = UUID.randomUUID().toString();
        endpoint.setId(dropId);
        log.debug("register {} - {}", dropId, endpoint);
        dynamicEndpointRegistrations.getRegistrations().add(endpoint);
        log.debug("registrations after {}", dynamicEndpointRegistrations.getRegistrations().size());
        return dropId;
    }

    public DropUnitEndpoint deregister(String dropId) {
        log.debug("registrations before {}", dynamicEndpointRegistrations.getRegistrations().size());
        for (DropUnitEndpoint registration : dynamicEndpointRegistrations.getRegistrations()) {
            if ((registration.getId() != null) && (registration.getId().equals(dropId))) {
                dynamicEndpointRegistrations.getRegistrations().remove(registration);
                log.debug("registrations after {}", dynamicEndpointRegistrations.getRegistrations().size());
                return registration;
            }
        }
        log.debug("registrations after {}", dynamicEndpointRegistrations.getRegistrations().size());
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
            log.warn("'request' is missing!");
            throw new DropUnitBadRequest("'request' is missing!");
        }
        notFoundEndpointRegistrations.getRegistrations().add(notFoundRequest);
    }

    // Utils

    public StringBuilder infoLoadedEndpoints(StringBuilder stringBuilder) {
        stringBuilder.append("staticRegistrations ").append(staticEndpointRegistrations.getRegistrations().size())
                .append(" dynamicRegistrations ").append(dynamicEndpointRegistrations.getRegistrations().size())
                .append(" not found ").append(notFoundEndpointRegistrations.getRegistrations().size());
        return stringBuilder;
    }
}
