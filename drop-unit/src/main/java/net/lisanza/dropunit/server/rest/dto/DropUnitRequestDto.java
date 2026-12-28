package net.lisanza.dropunit.server.rest.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DropUnitRequestDto {

    @JsonProperty("requestContentType")
    protected String requestContentType;

    @JsonProperty("requestBody")
    private String requestBody;

    @Override
    public String toString() {
        return "DropUnitRequestDto =>\n" +
                " req-ContentType = '" + requestContentType + "'\n" +
                " req-Body        = '" + requestBody + "'";
    }
}