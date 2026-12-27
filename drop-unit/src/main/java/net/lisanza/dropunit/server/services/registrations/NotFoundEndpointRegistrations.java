package net.lisanza.dropunit.server.services.registrations;

import net.lisanza.dropunit.server.services.data.ReceivedRequest;

import java.util.ArrayList;
import java.util.List;

public class NotFoundEndpointRegistrations {

    private final List<ReceivedRequest> registrations = new ArrayList<>();

    public List<ReceivedRequest> getRegistrations() {
        return registrations;
    }

    public void add(ReceivedRequest receivedRequest) {
        registrations.add(receivedRequest);
    }
}