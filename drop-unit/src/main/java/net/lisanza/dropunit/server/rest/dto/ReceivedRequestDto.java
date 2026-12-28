package net.lisanza.dropunit.server.rest.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.Hashtable;
import java.util.Map;

@Getter
@Setter
public class ReceivedRequestDto {

    private String path;

    private String queryString;

    private String method;

    private Map<String, String> headers = new Hashtable<>();

    // with-builders

    public ReceivedRequestDto withPath(String path) {
        this.path = path;
        return this;
    }

    public ReceivedRequestDto withQueryString(String queryString) {
        this.queryString = queryString;
        return this;
    }

    public ReceivedRequestDto withMethod(String method) {
        this.method = method;
        return this;
    }

    public ReceivedRequestDto withHeaders(Map<String, String> headers) {
        this.headers = headers;
        return this;
    }

    @Override
    public String toString() {
        return "{ path='" + path + '\'' +
                ", queryString='" + queryString + '\'' +
                ", method='" + method + '\'' +
                ", headers=" + headers +
                '}';
    }
}
