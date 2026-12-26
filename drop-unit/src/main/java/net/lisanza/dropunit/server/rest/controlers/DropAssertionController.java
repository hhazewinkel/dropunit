package net.lisanza.dropunit.server.rest.controlers;

import lombok.extern.slf4j.Slf4j;
import net.lisanza.dropunit.server.rest.constants.RequestMappings;
import net.lisanza.dropunit.server.rest.dto.DropUnitRegistrationResponseDto;
import net.lisanza.dropunit.server.rest.dto.ReceivedRequestDto;
import net.lisanza.dropunit.server.services.DropUnitEndpoint;
import net.lisanza.dropunit.server.services.EndpointRegistrationService;
import net.lisanza.dropunit.server.services.data.ReceivedRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static net.lisanza.dropunit.server.rest.constants.RequestMappings.URI_CLEARALLDROPS;
import static net.lisanza.dropunit.server.rest.constants.RequestMappings.URI_COUNT_DROPID;
import static net.lisanza.dropunit.server.rest.constants.RequestMappings.URI_COUNT_NOTFOUND;
import static net.lisanza.dropunit.server.rest.constants.RequestMappings.URI_GETALLDROPS;
import static net.lisanza.dropunit.server.rest.constants.RequestMappings.URI_GETALLNOTFOUNDS;
import static net.lisanza.dropunit.server.rest.constants.RequestMappings.URI_RECIEVED_DROPID_NUMBER;

@Slf4j
@RestController
@RequestMapping(path = RequestMappings.DROP_UNIT_SERVICE,
        produces = MediaType.APPLICATION_JSON_VALUE)
public class DropAssertionController {

    private final EndpointRegistrationService dropUnitService;

    public DropAssertionController(final EndpointRegistrationService dropUnitService) {
        this.dropUnitService = dropUnitService;
    }

    @DeleteMapping(path = URI_CLEARALLDROPS)
    public String clearAllDrop() {
        log.debug("Called clearAllDrop");
        return dropUnitService.dropDynamic();
    }

    @GetMapping(path = URI_GETALLDROPS)
    public Collection<DropUnitEndpoint> getAllDrop() {
        try {
            log.debug("Called getAllDrop");
            return dropUnitService.getDynamicRegistrations();

        } catch (Exception e) {
            log.warn("Failure generating response getAllDrop", e);

            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR, null, e);
        }
    }

    @GetMapping(path = URI_GETALLNOTFOUNDS)
    public Collection<ReceivedRequestDto> getNotFound() {
        try {
            log.debug("Called get all not found registrations.");

            List<ReceivedRequestDto> notFoundReceivedRequestDto =
                    new ArrayList<>();

            for (ReceivedRequest receivedRequest :
                    dropUnitService.getNotFoundRegistrations()) {

                notFoundReceivedRequestDto.add(
                        new ReceivedRequestDto()
                                .withPath(receivedRequest.getPath())
                                .withQueryString(receivedRequest.getQueryString())
                                .withMethod(receivedRequest.getMethod())
                                .withHeaders(receivedRequest.getHeaders()));
            }

            return notFoundReceivedRequestDto;

        } catch (Exception e) {
            log.warn("Failure generating response getNotFound", e);

            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR, null, e);
        }
    }

    @GetMapping(path = URI_COUNT_NOTFOUND)
    public DropUnitRegistrationResponseDto getCountNotFound() {
        try {
            log.debug("Called getCountNotFound");

            return new DropUnitRegistrationResponseDto()
                    .withResult("OK")
                    .withCount(dropUnitService.getNotFoundRegistrations().size());

        } catch (Exception e) {
            log.warn("Failure generating response getCountNotFound", e);

            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR, null, e);
        }
    }

    @GetMapping(path = URI_COUNT_DROPID)
    public DropUnitRegistrationResponseDto getDropCount(
            @PathVariable("dropId") String dropId) {

        try {
            log.debug("Called getDropCount");

            DropUnitEndpoint endpoint =
                    dropUnitService.lookupEndpoint(dropId);

            if (endpoint != null) {
                return new DropUnitRegistrationResponseDto()
                        .withId(dropId)
                        .withResult("OK")
                        .withCount(endpoint.getCount());
            }

        } catch (Exception e) {
            log.warn("Failure generating response getDropCount", e);
        }

        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "could not find endpoint:" + dropId);
    }

    @GetMapping(path = URI_RECIEVED_DROPID_NUMBER)
    public String getRecieved(
            @PathVariable("dropId") String dropId,
            @PathVariable("number") int number) {

        boolean found = false;

        try {
            log.debug("Called getRecieved");

            DropUnitEndpoint endpoint =
                    dropUnitService.lookupEndpoint(dropId);

            if (endpoint != null) {
                found = true;

                if ((0 < number)
                        && (number <= endpoint.getReceivedSize())) {

                    return endpoint.getReceived(number).getBody();
                }
            }

        } catch (Exception e) {
            log.warn("Failure generating response getRecieved", e);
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