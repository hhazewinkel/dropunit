package net.lisanza.dropunit.server.rest.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class DropUnitRequestPatternsDto {

    @JsonProperty("requestContentType")
    protected String requestContentType;

    @JsonProperty("requestBodyPatterns")
    private List<String> patterns;

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder()
                .append("DropUnitRequestPatternsDto =>\n")
                .append(" req-ContentType = '").append(requestContentType).append("'\n")
                .append(" req-Body-patterns= ");
        if (patterns.isEmpty()) {
            stringBuilder.append("''");
        } else {
            for (String patterns : patterns) {
                stringBuilder.append("'").append(patterns).append("'");
            }
        }
        return stringBuilder.toString();
    }
}