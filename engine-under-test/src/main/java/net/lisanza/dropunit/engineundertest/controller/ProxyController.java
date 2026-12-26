package net.lisanza.dropunit.engineundertest.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.Header;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpDelete;
import org.apache.http.client.methods.HttpEntityEnclosingRequestBase;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPatch;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.Enumeration;

import static org.apache.commons.lang3.ObjectUtils.isNotEmpty;
import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.http.HttpHeaders.CONTENT_TYPE;
import static org.springframework.http.HttpHeaders.COOKIE;
import static org.springframework.http.HttpHeaders.LOCATION;
import static org.springframework.http.HttpHeaders.SET_COOKIE;
import static org.springframework.http.HttpHeaders.USER_AGENT;

@Slf4j
@Controller
public class ProxyController {

    private final String proxyUrl;
    private final HttpClient client;

    public ProxyController(@Value("${proxyUrl}") String proxyUrl) {
        this.proxyUrl = proxyUrl;
        client = HttpClientBuilder.create()
                .disableRedirectHandling()
                .build();
    }

    @GetMapping("/**")
    public ResponseEntity proxyGet(HttpServletRequest request) {
        log.info("GET: {}", request.getRequestURI());
        return buildProxyRequest(request, new HttpGet());
    }

    @PostMapping("/**")
    public ResponseEntity<String> proxyPost(
            HttpServletRequest request,
            @RequestBody(required = false) String content) {
        log.info("POST: {}", request.getRequestURI());
        log.debug("POST content: {}", content);
        return buildProxyRequest(request, new HttpPost(), content);
    }

    @PutMapping("/**")
    public ResponseEntity proxyPut(HttpServletRequest request,
                                   @RequestBody(required = false) String content) {
        log.info("PUT: {}", request.getRequestURI());
        log.debug("PUT content: {}", content);
        return buildProxyRequest(request, new HttpPut(), content);
    }

    @DeleteMapping("/**")
    public ResponseEntity proxyDelete(HttpServletRequest request) {
        log.info("DELETE: {}", request.getRequestURI());
        return buildProxyRequest(request, new HttpDelete());
    }

    @PatchMapping("/**")
    public ResponseEntity proxyPatch(HttpServletRequest request,
                                     @RequestBody(required = false) String content) {
        log.info("PATCH: {}", request.getRequestURI());
        log.debug("PATCH content: {}", content);
        return buildProxyRequest(request, new HttpPatch(), content);
    }

    private ResponseEntity buildProxyRequest(HttpServletRequest request,
                                             HttpEntityEnclosingRequestBase method,
                                             String content) {
        if (content == null) {
            content = "";
        }
        StringEntity entity = new StringEntity(content, "UTF-8");
        method.setEntity(entity);
        return buildProxyRequest(request, method);
    }

    private ResponseEntity buildProxyRequest(HttpServletRequest request,
                                             HttpRequestBase method) {
        log.info("proxy method: '{}' path: '{}' query: '{}'", method.getMethod(), request.getRequestURI(), request.getQueryString());
        try {
            method.setURI(new URI(proxyUrl + constructUrl(request)));
            buildProxyRequestHeaders(request, method, AUTHORIZATION);
            buildProxyRequestHeaders(request, method, USER_AGENT);
            buildProxyRequestHeaders(request, method, CONTENT_TYPE);
            buildProxyRequestHeaders(request, method, LOCATION);
            buildProxyRequestHeaders(request, method, COOKIE);
            buildProxyRequestHeaders(request, method, SET_COOKIE);

            return buildProxyResponse(client.execute(method));
        } catch (URISyntaxException e) {
            log.info(e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        } catch (IOException e) {
            log.info(e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }

    private void buildProxyRequestHeaders(HttpServletRequest request,
                                          HttpRequestBase method,
                                          String name) {
        Enumeration<String> hdrs = request.getHeaders(name);
        String value;
        while (hdrs.hasMoreElements()) {
            value = hdrs.nextElement();
            log.info("proxy " + name + ": '{}'", value);
            method.setHeader(name, value);
        }
    }

    private String constructUrl(HttpServletRequest request) {
        if (isNotEmpty(request.getQueryString())) {
            log.info("constructUrl: '{}' ? '{}'", request.getRequestURI(), request.getQueryString());
            return request.getRequestURI() + "?" + request.getQueryString();
        } else {
            log.info("constructUrl: '{}'", request.getRequestURI());
            return request.getRequestURI();
        }
    }

    private ResponseEntity<String> buildProxyResponse(
            HttpResponse response) throws IOException {
        ResponseEntity.BodyBuilder responseBuilder = ResponseEntity
                .status(response.getStatusLine().getStatusCode());
        buildHeaders(response, responseBuilder);

        if (response.getEntity() != null) {
            String body = EntityUtils.toString(
                    response.getEntity(), StandardCharsets.UTF_8);
            printResponse(response, body);
            return responseBuilder.body(body);
        }
        return responseBuilder.build();
    }

    private void buildHeaders(HttpResponse response,
                              ResponseEntity.BodyBuilder responseBuilder) {
        buildHeaders(response, responseBuilder, AUTHORIZATION);
        buildHeaders(response, responseBuilder, CONTENT_TYPE);
        buildHeaders(response, responseBuilder, LOCATION);
        buildHeaders(response, responseBuilder, COOKIE);
        buildHeaders(response, responseBuilder, SET_COOKIE);
    }

    private void buildHeaders(HttpResponse response,
                              ResponseEntity.BodyBuilder responseBuilder,
                              String hdrName) {
        Header[] headers = response.getHeaders(hdrName);
        for (Header header : headers) {
            responseBuilder.header(header.getName(), header.getValue());
        }
    }

    private void printResponse(HttpResponse response, String body) {
        log.info("build response: {}", response.getStatusLine());
        for (Header header : response.getAllHeaders()) {
            log.debug("Header: {}", header.getName());
        }
        log.info("build response: {}", body);
    }
}

