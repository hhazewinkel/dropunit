package net.lisanza.dropunit.server.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import net.lisanza.dropunit.server.rest.dto.DropUnitParametersDto;
import net.lisanza.dropunit.server.services.DropUnitEndpointRequest;

import java.util.Map;

import static org.apache.commons.lang3.StringUtils.isEmpty;

@Getter
@Setter
public class EndpointDocument {

    /**
     * The URL path for which this endpoint.
     */
    private String path;

    /**
     * The HTTP method to which this endpoint will react.
     */
    private String method;

    /**
     * The headers on which this endpoint will react.
     */
    private DropUnitParametersDto parameters;

    /**
     * The headers on which this endpoint will react.
     */
    private Map<String, String> headers;

    /**
     * The delay in lillis beofre the response is returned.
     */
    private int delay;

    /**
     * Patterns that must be matched in the request.
     */
    private DropUnitEndpointRequest request;

    /**
     * The HTTP response code with which this endpoint will react.
     */
    private int responseCode;

    /**
     * The headers with which this endpoint will react in the response.
     */
    private Map<String, String> responseHeaders;

    /**
     * The content-type with which this endpoint will react in the response.
     */
    private String responseContentType;

    /**
     * The response body with which this endpoint will react.
     */
    private String responseBodyFileName;

    @JsonProperty
    public String getResponseBodyFileName() {
        if (isEmpty(responseBodyFileName)) {
            return null;
        }
        if (isEmpty(System.getenv("PREFIX"))) {
            return responseBodyFileName;
        } else {
            return System.getenv("PREFIX") + responseBodyFileName;
        }
    }

    @JsonProperty
    public void setResponseBodyFileName(String responseBodyFileName) {
        this.responseBodyFileName = responseBodyFileName;
    }

    @Override
    public String toString() {
        return "{ path='" + path + '\'' +
                ", method='" + method + '\'' +
                ", headers=" + toStringHeaders(headers) +
                ", delay='" + delay + '\'' +
                ", responseCode=" + responseCode +
                ", responseHeaders=" + toStringHeaders(responseHeaders) +
                ", responseContentType='" + responseContentType + '\'' +
                ", responseBodyFileName='" + responseBodyFileName + '\'' +
                '}';
    }

    private String toStringHeaders(Map<String, String> hdrs) {
        if (hdrs != null) {
            StringBuffer hdrsBuffer = new StringBuffer();
            for (String hdrKey : hdrs.keySet()) {
                hdrsBuffer.append('\'')
                        .append(hdrKey).append(": ")
                        .append(hdrs.get(hdrKey))
                        .append('\'').append(',');
            }
            return hdrsBuffer.toString();
        } else {
            return "'',";
        }
    }
}