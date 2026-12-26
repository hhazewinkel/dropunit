package net.lisanza.dropunit.server.rest.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DropUnitHeaderDto {

    @JsonProperty("name")
    private String name;

    @JsonProperty("value")
    private String value;

    public DropUnitHeaderDto() {
    }

    public DropUnitHeaderDto(String name, String value) {
        this.name = name;
        this.value = value;
    }
}
