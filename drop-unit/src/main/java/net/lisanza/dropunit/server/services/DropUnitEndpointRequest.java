package net.lisanza.dropunit.server.services;

import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class DropUnitEndpointRequest {

    protected String contentType;

    private List<String> patterns;

    // Builders

    public DropUnitEndpointRequest withContentType(String contentType) {
        this.contentType = contentType;
        return this;
    }

    public DropUnitEndpointRequest withBody(String body) {
        this.patterns = new ArrayList<>();
        this.patterns.add(body);
        return this;
    }

    public DropUnitEndpointRequest withPatterns(List<String> patterns) {
        this.patterns = new ArrayList<>();
        if (patterns != null) {
            this.patterns.addAll(patterns);
        }
        return this;
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder()
                .append("DropUnitEndpointRequestPatterns =>\n")
                .append(" contentType = '").append(contentType).append("'\n")
                .append(" patterns= ");
        if (patterns.isEmpty()) {
            stringBuilder.append("''");
        } else {
            for (String patterns : patterns) {
                stringBuilder.append("'").append(patterns).append("' ");
            }
        }
        return stringBuilder.toString();
    }

    // hashCode

    @Override
    public int hashCode() {
        return new HashCodeBuilder()
                .append(contentType)
                .append(patterns)
                .toHashCode();
    }
}
