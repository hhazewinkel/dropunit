package net.lisanza.dropunit.server.rest.dto;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Getter;
import lombok.Setter;

import java.util.LinkedHashMap;

import static org.apache.commons.lang3.StringUtils.isNotEmpty;

@Getter
@Setter
@JsonPropertyOrder({"matchAll", "matchValue", "included", "excluded"})
public class DropUnitParametersDto {

    @JsonProperty("matchAll")
    private boolean matchAll;

    @JsonProperty("matchValue")
    private boolean matchValue;

    @JsonProperty("included")
    private LinkedHashMap<String, String> included = new LinkedHashMap<>();

    @JsonProperty("excluded")
    private LinkedHashMap<String, String> excluded = new LinkedHashMap<>();

    public DropUnitParametersDto withMatchAll(boolean matchAll) {
        this.matchAll = matchAll;
        return this;
    }

    public DropUnitParametersDto withMatchValue(boolean matchValue) {
        this.matchValue = matchValue;
        return this;
    }

    public DropUnitParametersDto withParameter(String key, String value) {
        this.included.put(key, value);
        return this;
    }

    public DropUnitParametersDto withParameterString(String parameterString) {
        if (isNotEmpty(parameterString)) {
            // split into parameters (key / value cobinations)
            for (String pair : parameterString.split("&")) {
                final String[] keyValue = pair.split("=");
                withParameter(keyValue[0], keyValue[1]);
            }
        }
        return this;
    }

    public DropUnitParametersDto withoutParameter(String key, String value) {
        this.excluded.put(key, value);
        return this;
    }
}
