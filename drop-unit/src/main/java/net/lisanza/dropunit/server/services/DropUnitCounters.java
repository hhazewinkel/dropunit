package net.lisanza.dropunit.server.services;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;

@Component
public class DropUnitCounters {

    private final AtomicLong getCounter = new AtomicLong();
    private final AtomicLong postCounter = new AtomicLong();
    private final AtomicLong putCounter = new AtomicLong();
    private final AtomicLong deleteCounter = new AtomicLong();
    private final AtomicLong patchCounter = new AtomicLong();

    public long incrementGet() {
        return getCounter.incrementAndGet();
    }

    public long incrementPost() {
        return postCounter.incrementAndGet();
    }

    public long incrementPut() {
        return putCounter.incrementAndGet();
    }

    public long incrementDelete() {
        return deleteCounter.incrementAndGet();
    }

    public long incrementPatch() {
        return patchCounter.incrementAndGet();
    }

    public long getTotal() {
        return getCounter.get()
                + postCounter.get()
                + putCounter.get()
                + deleteCounter.get()
                + patchCounter.get();
    }

    public void reset() {
        getCounter.set(0);
        postCounter.set(0);
        putCounter.set(0);
        deleteCounter.set(0);
        patchCounter.set(0);
    }
}