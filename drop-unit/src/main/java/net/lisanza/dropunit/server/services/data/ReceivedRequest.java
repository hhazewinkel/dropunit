package net.lisanza.dropunit.server.services.data;

import lombok.Getter;
import net.lisanza.dropunit.server.rest.dto.DropUnitHeaderDto;

import java.util.Hashtable;
import java.util.List;
import java.util.Map;

import static org.apache.commons.lang3.StringUtils.isNotEmpty;

@Getter
public class ReceivedRequest {

    private String path;

    private String queryString;

    private String method;

    private Map<String, String> headers = new Hashtable<>();

    private String body;

    public void addHeader(String name, String value) {
        this.headers.put(name, value);
    }

    public String getContentType() {
        return headers.get("Content-Type");
    }

    // with-builders

    public ReceivedRequest withPath(String path) {
        this.path = path;
        return this;
    }

    public ReceivedRequest withQueryString(String queryString) {
        this.queryString = queryString;
        return this;
    }

    public ReceivedRequest withMethod(String method) {
        this.method = method;
        return this;
    }

    public ReceivedRequest withHeaders(List<DropUnitHeaderDto> headers) {
        for (DropUnitHeaderDto header : headers) {
            this.headers.put(header.getName(), header.getValue());
        }
        return this;
    }

    public ReceivedRequest withReceived(String received) {
        this.body = received;
        return this;
    }

    // complex getters

    public String getUrl() {
        StringBuffer url = new StringBuffer();
        if (!path.startsWith("/")) {
            url.append('/');
        }
        url.append(path);
        if (isNotEmpty(queryString)) {
            url.append('?').append(queryString);
        }
        return url.toString();
    }

    // toString

    @Override
    public String toString() {
        return new StringBuilder()
                .append("ReceivedRequest { ")
                .append("path='").append(path).append('\'')
                .append(", queryString='").append(queryString).append('\'')
                .append(", method='").append(method).append('\'')
                .append(", headers=").append(headers)
                .append(", body=").append(body)
                .append('}').toString();
    }
}
