package net.lisanza.dropunit.server.services.registrations;

import net.lisanza.dropunit.server.services.DropUnitEndpoint;
import net.lisanza.dropunit.server.services.exceptions.DropUnitBadRequest;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;

public class EndpointRegistrationList extends ArrayList<DropUnitEndpoint> {

    private static final Logger LOGGER = LoggerFactory.getLogger(EndpointRegistrationList.class);

    public DropUnitEndpoint findById(final String dropId) {
        if (StringUtils.isEmpty(dropId)) {
            LOGGER.warn("'dropId' is missing!");
            throw new DropUnitBadRequest("'dropId' is missing!");
        }
        DropUnitEndpoint endpoint = findInList(dropId);
        if (endpoint == null) {
            LOGGER.warn("no endpoint registered for {}", dropId);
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