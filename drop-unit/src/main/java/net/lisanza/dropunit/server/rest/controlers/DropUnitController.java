package net.lisanza.dropunit.server.rest.controlers;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import net.lisanza.dropunit.server.rest.constants.RequestMappings;
import net.lisanza.dropunit.server.services.DropUnitCounters;
import net.lisanza.dropunit.server.services.DropUnitEndpoint;
import net.lisanza.dropunit.server.services.EndpointLookupService;
import net.lisanza.dropunit.server.services.data.ReceivedRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Enumeration;

@Slf4j
@RestController
@RequestMapping(RequestMappings.ROOT_SERVICE)
public class DropUnitController {

    private final DropUnitCounters dropUnitCounters;
    private final EndpointLookupService lookupService;

    public DropUnitController(EndpointLookupService lookupService,
                              DropUnitCounters dropUnitCounters) {
        this.lookupService = lookupService;
        this.dropUnitCounters = dropUnitCounters;
    }

    @GetMapping("/**")
    public ResponseEntity<String> dropUnitGet(HttpServletRequest request) {
        dropUnitCounters.incrementGet();
        return executeDropUnit(request, "GET", "");
    }

    @PostMapping("/**")
    public ResponseEntity<String> dropUnitPost(HttpServletRequest request,
                                               @RequestBody(required = false) String content) {
        dropUnitCounters.incrementPost();
        return executeDropUnit(request, "POST", content);
    }

    @PutMapping("/**")
    public ResponseEntity<String> dropUnitPut(HttpServletRequest request,
                                              @RequestBody(required = false) String content) {
        dropUnitCounters.incrementPut();
        return executeDropUnit(request, "PUT", content);
    }

    @DeleteMapping("/**")
    public ResponseEntity<String> dropUnitDelete(HttpServletRequest request,
                                                 @RequestBody(required = false) String content) {
        dropUnitCounters.incrementDelete();
        return executeDropUnit(request, "DELETE", content);
    }

    @PatchMapping("/**")
    public ResponseEntity<String> dropUnitPatch(HttpServletRequest request,
                                                @RequestBody(required = false) String content) {
        dropUnitCounters.incrementPatch();
        return executeDropUnit(request, "PATCH", content);
    }

    public ResponseEntity<String> executeDropUnit(HttpServletRequest request,
                                                  String method,
                                                  String content) {
        ReceivedRequest receivedRequest = new ReceivedRequest()
                .withPath(getRequestPath(request))
                .withQueryString(request.getQueryString())
                .withMethod(method)
                .withReceived(content);
        Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames != null && headerNames.hasMoreElements()) {
            String name = headerNames.nextElement();
            receivedRequest.addHeader(name, request.getHeader(name));
        }
        log.debug("received request: {}", receivedRequest);
        return processReceivedRequest(receivedRequest);
    }

    private String getRequestPath(HttpServletRequest request) {
        return request.getRequestURI()
                .substring(request.getContextPath().length());
    }

    public ResponseEntity<String> processReceivedRequest(ReceivedRequest receivedRequest) {
        if (receivedRequest == null) {
            log.warn("'received request' is missing!");
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "'received request' is missing!");
        }
        DropUnitEndpoint endpoint =
                lookupService.lookupEndpoint(receivedRequest);
        log.debug(endpoint.requestInfoString());
        return generateResponse(endpoint);
    }

    private ResponseEntity<String> generateResponse(DropUnitEndpoint endpoint) {
        waitToRespond(endpoint.getDelay());
        ResponseEntity.BodyBuilder responseBuilder =
                buildResponse(endpoint);
        addHeaders(endpoint, responseBuilder);
        if (endpoint.getResponse() != null) {
            addContentType(endpoint, responseBuilder);
            return addContent(endpoint, responseBuilder);
        }
        return responseBuilder.build();
    }

    private ResponseEntity.BodyBuilder buildResponse(DropUnitEndpoint dropUnitEndpoint) {
        int responseCode = dropUnitEndpoint.getResponse().getCode();
        log.info("response code: {}", responseCode);
        return ResponseEntity.status(responseCode);
    }

    private void addHeaders(DropUnitEndpoint dropUnitEndpoint,
                            ResponseEntity.BodyBuilder responseBuilder) {
        if (dropUnitEndpoint.getResponse().getHeaders() != null
                && !dropUnitEndpoint.getResponse().getHeaders().isEmpty()) {
            for (String hdrKey : dropUnitEndpoint.getResponse().getHeaders().keySet()) {
                responseBuilder.header(hdrKey,
                        dropUnitEndpoint.getResponse()
                                .getHeaders().get(hdrKey));
            }
        }
    }

    private void addContentType(DropUnitEndpoint dropUnitEndpoint,
                                ResponseEntity.BodyBuilder responseBuilder) {
        if (dropUnitEndpoint.getResponse().getContentType() != null) {
            responseBuilder.header(
                    HttpHeaders.CONTENT_TYPE,
                    dropUnitEndpoint.getResponse().getContentType());
        }
    }

    private ResponseEntity<String> addContent(DropUnitEndpoint dropUnitEndpoint,
                                              ResponseEntity.BodyBuilder responseBuilder) {
        if (dropUnitEndpoint.getResponse().getBody() != null) {
            return responseBuilder.body(
                    dropUnitEndpoint.getResponse().getBody());
        }
        return responseBuilder.body("");
    }

    private void waitToRespond(int delay) {
        if (delay > 0) {
            try {
                Thread.sleep(delay);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}