package net.lisanza.dropunit.server.services;

import com.fasterxml.jackson.annotation.JsonProperty;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import java.util.concurrent.atomic.AtomicLong;

@XmlRootElement(name = "DropUnitCount")
public class DropUnitCounters {


    @XmlElement(name = "GET")
    @JsonProperty(value = "GET")
    private final AtomicLong getCounter = new AtomicLong();

    @XmlElement(name = "POST")
    @JsonProperty("POST")
    private final AtomicLong postCounter = new AtomicLong();

    @XmlElement(name = "PUT")
    @JsonProperty(value = "PUT")
    private final AtomicLong putCounter = new AtomicLong();

    @XmlElement(name = "DELETE")
    @JsonProperty(value = "DELETE")
    private final AtomicLong deleteCounter = new AtomicLong();

    @XmlElement(name = "PATCH")
    @JsonProperty(value = "PATCH")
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