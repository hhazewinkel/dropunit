package net.lisanza.dropunit.server.services.registrations;

import lombok.Getter;
import net.lisanza.dropunit.server.services.data.ReceivedRequest;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Getter
@Component
public class NotFoundEndpointRegistrations {

    private final List<ReceivedRequest> registrations = new ArrayList<>();

    public void add(ReceivedRequest receivedRequest) {
        registrations.add(receivedRequest);
    }
}