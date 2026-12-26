package net.lisanza.dropunit.server.rest.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DropUnitRegistrationResponseDto {

    @JsonProperty("id")
    private String id;

    @JsonProperty("result")
    private String result;

    @JsonProperty("count")
    private int count;

    public DropUnitRegistrationResponseDto withId(String id) {
        this.id = id;
        return this;
    }

    public DropUnitRegistrationResponseDto withResult(String result) {
        this.result = result;
        return this;
    }

    public DropUnitRegistrationResponseDto withCount(int count) {
        this.count = count;
        return this;
    }

    @Override
    public String toString() {
        return "EndpointRegistration =>\n" +
                " id          = '" + id + "'\n" +
                " result      = '" + result + "'\n" +
                " count = '" + count + "'";
    }
}