package net.lisanza.dropunit.server.services.registrations;

import net.lisanza.dropunit.server.services.data.ReceivedRequest;
import org.springframework.stereotype.Component;

/**
 * all recevied request that are not registered
 */
@Component
public class NotFoundEndpointRegistrations extends AbstractEndpointRegistrations<ReceivedRequest> {
}