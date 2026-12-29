package net.lisanza.dropunit.server.services.registrations;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;

@Slf4j
public class AbstractEndpointRegistrations<Type> {

    @Getter
    private final ArrayList<Type> registrations = new ArrayList<>();

    public int size() {
        return registrations.size();
    }

    public void clear() {
        registrations.clear();
    }

    public void add(Type endpoint) {
        registrations.add(endpoint);
    }

    public void remove(Type endpoint) {
        registrations.remove(endpoint);
    }
}