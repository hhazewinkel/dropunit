package net.lisanza.dropunit.server.rest.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DropUnitResponseDto {

    @JsonProperty("responseContentType")
    private String responseContentType;

    @JsonProperty("responseBody")
    private String responseBody;

    @Override
    public String toString() {
        return "DropUnitResponseDto =>\n" +
                " resp-ContentType='" + responseContentType + "'\n" +
                " resp-Body       ='" + responseBody + "'";
    }
}