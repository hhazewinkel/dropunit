package net.lisanza.dropunit.server.rest.controlers;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import net.lisanza.dropunit.server.rest.constants.RequestMappings;
import net.lisanza.dropunit.server.rest.dto.DropUnitEndpointDto;
import net.lisanza.dropunit.server.rest.dto.DropUnitRegistrationResponseDto;
import net.lisanza.dropunit.server.rest.dto.DropUnitRequestPatternsDto;
import net.lisanza.dropunit.server.services.DropUnitEndpoint;
import net.lisanza.dropunit.server.services.DropUnitEndpointRequest;
import net.lisanza.dropunit.server.services.DropUnitEndpointResponse;
import net.lisanza.dropunit.server.services.EndpointRegistrationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import static net.lisanza.dropunit.server.rest.constants.RequestMappings.URI_DELIVERY_ENDPOINT;
import static net.lisanza.dropunit.server.rest.constants.RequestMappings.URI_DELIVERY_ENDPOINT_DROPID;
import static net.lisanza.dropunit.server.rest.constants.RequestMappings.URI_DELIVERY_ENDPOINT_DROPID_REQUESTBODY;
import static net.lisanza.dropunit.server.rest.constants.RequestMappings.URI_DELIVERY_ENDPOINT_DROPID_RESPONSEBODY;

@Slf4j
@RestController
@RequestMapping(path = RequestMappings.DROP_UNIT_SERVICE,
        produces = MediaType.APPLICATION_JSON_VALUE)
public class DropRegistrationController {

    private final EndpointRegistrationService endpointRegistrationService;

    public DropRegistrationController(
            EndpointRegistrationService endpointRegistrationService) {
        this.endpointRegistrationService = endpointRegistrationService;
    }

    @PostMapping(path = URI_DELIVERY_ENDPOINT,
            consumes = MediaType.APPLICATION_JSON_VALUE)
    public DropUnitRegistrationResponseDto registerEndpoint(
            @Valid @RequestBody DropUnitEndpointDto dto) {
        try {
            log.debug("Called registerEndpoint: {} {}",
                    dto.getMethod(), dto.getUrl());
            return new DropUnitRegistrationResponseDto()
                    .withResult("OK")
                    .withId(endpointRegistrationService.registerDynamic(
                            new DropUnitEndpoint()
                                    .withUrl(dto.getUrl())
                                    .withParameters(dto.getRequestParameters())
                                    .withHeaders(dto.getRequestHeaders())
                                    .withMethod(dto.getMethod())
                                    .withResponse(new DropUnitEndpointResponse()
                                            .withCode(dto.getResponseCode())
                                            .withHeaders(dto.getResponseHeaders()))
                                    .withDelay(dto.getResponseDelay())));
        } catch (Exception e) {
            log.warn("Failure in registration of endpoint", e);
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR, null, e);
        }
    }

    @PostMapping(path = URI_DELIVERY_ENDPOINT_DROPID_REQUESTBODY,
            consumes = MediaType.APPLICATION_JSON_VALUE)
    public DropUnitRegistrationResponseDto registerRequestPatterns(
            @PathVariable("dropId") String dropId,
            @Valid @RequestBody DropUnitRequestPatternsDto requestDto) {
        try {
            log.debug("Called registerRequestPatterns {}", dropId);
            return new DropUnitRegistrationResponseDto()
                    .withId(dropId)
                    .withResult(endpointRegistrationService.registerRequest(
                            dropId,
                            new DropUnitEndpointRequest()
                                    .withContentType(requestDto.getRequestContentType())
                                    .withPatterns(requestDto.getPatterns())));
        } catch (Exception e) {
            log.warn(
                    "Failure generating response registerDropUnitRequestBody", e);
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR, null, e);
        }
    }

    @PutMapping(path = URI_DELIVERY_ENDPOINT_DROPID_REQUESTBODY)
    public DropUnitRegistrationResponseDto registerRequestBody(
            HttpServletRequest request,
            @PathVariable("dropId") String dropId,
            @RequestBody(required = false) String requestBody) {
        try {
            log.debug("Called registerRequestBody {}", dropId);
            return new DropUnitRegistrationResponseDto()
                    .withId(dropId)
                    .withResult(endpointRegistrationService.registerRequest(
                            dropId,
                            new DropUnitEndpointRequest()
                                    .withContentType(request.getContentType())
                                    .withBody(requestBody)));
        } catch (Exception e) {
            log.warn(
                    "Failure generating response registerDropUnitRequestBody", e);
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR, null, e);
        }
    }

    @PutMapping(path = URI_DELIVERY_ENDPOINT_DROPID_RESPONSEBODY)
    public DropUnitRegistrationResponseDto registerResponseBody(
            HttpServletRequest request,
            @PathVariable("dropId") String dropId,
            @RequestBody(required = false) String responseBody) {
        try {
            log.debug("Called registerResponseBody {}", dropId);
            return new DropUnitRegistrationResponseDto()
                    .withId(dropId)
                    .withResult(endpointRegistrationService.registerResponse(
                            dropId,
                            new DropUnitEndpointResponse()
                                    .withContentType(request.getContentType())
                                    .withBody(responseBody)));
        } catch (Exception e) {
            log.warn(
                    "Failure generating response putDropUnitResponseBody", e);
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR, null, e);
        }
    }

    @DeleteMapping(path = URI_DELIVERY_ENDPOINT_DROPID)
    public DropUnitRegistrationResponseDto deleteEndpoint(
            @PathVariable("dropId") String dropId) {

        boolean found = false;

        try {
            log.debug("Called deleteEndpoint");

            DropUnitEndpoint endpoint =
                    endpointRegistrationService.deregister(dropId);

            if (endpoint != null) {
                found = true;

                return new DropUnitRegistrationResponseDto()
                        .withId(dropId)
                        .withResult("deleted")
                        .withCount(endpoint.getCount());
            }

        } catch (Exception e) {
            log.warn("Failure generating response deleteEndpoint", e);
        }

        if (found) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "could not find endpoint:" + dropId);
        } else {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}