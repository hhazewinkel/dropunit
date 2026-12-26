package net.lisanza.dropunit.server.services.registrations;

import lombok.extern.slf4j.Slf4j;
import net.lisanza.dropunit.server.services.DropUnitEndpoint;
import net.lisanza.dropunit.server.services.exceptions.DropUnitBadRequest;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;

@Slf4j
public class EndpointRegistrationList extends ArrayList<DropUnitEndpoint> {

    public DropUnitEndpoint findById(final String dropId) {
        if (StringUtils.isEmpty(dropId)) {
            log.warn("'dropId' is missing!");
            throw new DropUnitBadRequest("'dropId' is missing!");
        }
        DropUnitEndpoint endpoint = findInList(dropId);
        if (endpoint == null) {
            log.warn("no endpoint registered for {}", dropId);
        }
        return endpoint;
    }

    public DropUnitEndpoint findInList(String dropId) {
        for (DropUnitEndpoint endpoint : this) {
            if (dropId.equals(endpoint.getId())) {
                return endpoint;
            }
        }
        return null;
    }
}