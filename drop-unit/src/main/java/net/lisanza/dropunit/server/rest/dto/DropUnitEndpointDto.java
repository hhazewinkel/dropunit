package net.lisanza.dropunit.server.rest.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

import static org.apache.commons.lang3.StringUtils.isNotEmpty;

@Getter
@Setter
public class DropUnitEndpointDto {

    @JsonProperty("url")
    private String url;

    @JsonProperty("method")
    private String method;

    @JsonProperty("requestParameters")
    private DropUnitParametersDto requestParameters;

    @JsonProperty("requestHeaders")
    private List<DropUnitHeaderDto> requestHeaders = new ArrayList<>();

    @JsonProperty("responseCode")
    private int responseCode;

    @JsonProperty("responseHeaders")
    private List<DropUnitHeaderDto> responseHeaders = new ArrayList<>();

    @JsonProperty("responseDelay")
    private int responseDelay;

    public void setUrl(String url) {
        if (isNotEmpty(url)) {
            String[] uriParts = url.split("\\?", 2);
        }
        this.url = url;
    }

    public void addRequestHeader(DropUnitHeaderDto requestHeader) {
        this.requestHeaders.add(requestHeader);
    }


    public void addResponseHeader(DropUnitHeaderDto ResponseHeader) {
        this.responseHeaders.add(ResponseHeader);
    }

    @Override
    public String toString() {
        return "DropUnitEndpointDto{" +
                "url='" + url + '\'' +
                ", method='" + method + '\'' +
                ", requestHeaders=" + requestHeaders +
                ", responseHeaders=" + responseHeaders +
                ", responseDelay=" + responseDelay +
                '}';
    }
}