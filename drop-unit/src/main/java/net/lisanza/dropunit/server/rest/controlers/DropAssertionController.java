package net.lisanza.dropunit.server.rest.controlers;

import lombok.extern.slf4j.Slf4j;
import net.lisanza.dropunit.server.rest.constants.RequestMappings;
import net.lisanza.dropunit.server.rest.dto.DropUnitRegistrationResponseDto;
import net.lisanza.dropunit.server.rest.dto.ReceivedRequestDto;
import net.lisanza.dropunit.server.services.DropUnitEndpoint;
import net.lisanza.dropunit.server.services.EndpointRegistrationService;
import net.lisanza.dropunit.server.services.data.ReceivedRequest;
import net.lisanza.dropunit.server.services.exceptions.DropUnitNotFound;

import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.InternalServerErrorException;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static net.lisanza.dropunit.server.rest.constants.RequestMappings.URI_CLEARALLDROPS;
import static net.lisanza.dropunit.server.rest.constants.RequestMappings.URI_COUNT_DROPID;
import static net.lisanza.dropunit.server.rest.constants.RequestMappings.URI_COUNT_NOTFOUND;
import static net.lisanza.dropunit.server.rest.constants.RequestMappings.URI_DELIVERY_ENDPOINT_DROPID;
import static net.lisanza.dropunit.server.rest.constants.RequestMappings.URI_GETALLDROPS;
import static net.lisanza.dropunit.server.rest.constants.RequestMappings.URI_GETALLNOTFOUNDS;
import static net.lisanza.dropunit.server.rest.constants.RequestMappings.URI_RECIEVED_DROPID_NUMBER;

@Slf4j
@Produces(MediaType.APPLICATION_JSON) // we produce always JSON. We might read other media types.
@Path(RequestMappings.DROP_UNIT_SERVICE)
public class DropAssertionController {
    
    private final EndpointRegistrationService dropUnitService;

    public DropAssertionController(EndpointRegistrationService dropUnitService) {
        this.dropUnitService = dropUnitService;
    }

    @DELETE
    @Path(URI_CLEARALLDROPS)
    public String clearAllDrop() {
        log.debug("Called clearAllDrop");
        return dropUnitService.dropDynamic();
    }

    @GET
    @Path(URI_GETALLDROPS)
    public Collection<DropUnitEndpoint> getAllDrop() {
        try {
            log.debug("Called getAllDrop");
            return dropUnitService.getStaticEndpointRegistrations();
        } catch (Exception e) {
            log.warn("Failure generating response getAllDrop", e);
        }
        throw new InternalServerErrorException();
    }

    @GET
    @Path(URI_GETALLNOTFOUNDS)
    public Collection<ReceivedRequestDto> getNotFound() {
        try {
            log.debug("Called get all not found registrations.");
            List<ReceivedRequestDto> notFoundReceivedRequestDto = new ArrayList<>();
            for (ReceivedRequest receivedRequest: dropUnitService.getAllNotFound()) {
                notFoundReceivedRequestDto.add(new ReceivedRequestDto()
                        .withPath(receivedRequest.getPath())
                        .withQueryString(receivedRequest.getQueryString())
                        .withMethod(receivedRequest.getMethod())
                        .withHeaders(receivedRequest.getHeaders()));
            }
            return notFoundReceivedRequestDto;
        } catch (Exception e) {
            log.warn("Failure generating response getNotFound", e);
        }
        throw new InternalServerErrorException();
    }

    @GET
    @Path(URI_COUNT_NOTFOUND)
    public DropUnitRegistrationResponseDto getCountNotFound() {
        try {
            log.debug("Called getCountNotFound");
            return new DropUnitRegistrationResponseDto()
                    .withResult("OK")
                    .withCount(dropUnitService.getAllNotFound().size());
        } catch (Exception e) {
            log.warn("Failure generating response getCountNotFound", e);
        }
        throw new InternalServerErrorException();
    }

    @GET
    @Path(URI_COUNT_DROPID)
    public DropUnitRegistrationResponseDto getDropCount(@PathParam("dropId") String dropId) {
        try {
            log.debug("Called getDropCount");
            DropUnitEndpoint endpoint = dropUnitService.lookupEndpoint(dropId);
            if (endpoint != null) {
                return new DropUnitRegistrationResponseDto()
                        .withId(dropId)
                        .withResult("OK")
                        .withCount(endpoint.getCount());
            }
        } catch (Exception e) {
            log.warn("Failure generating response getDropCount", e);
        }
        throw new DropUnitNotFound("could not find endpoint:" + dropId);
    }

    @DELETE
    @Path(URI_DELIVERY_ENDPOINT_DROPID)
    public DropUnitRegistrationResponseDto deleteEndpoint(@PathParam("dropId") String dropId) {
        boolean found = false;
        try {
            log.debug("Called deleteEndpoint");
            DropUnitEndpoint endpoint = dropUnitService.deregister(dropId);
            if (endpoint != null) {
                found = true;
                return new DropUnitRegistrationResponseDto()
                        .withId(dropId)
                        .withResult("deleted")
                        .withCount(endpoint.getCount());
            }
        } catch (Exception e) {
            log.warn("Failure generating response getDropCount", e);
        }
        if (found) {
            throw new DropUnitNotFound("could not find endpoint:" + dropId);
        } else {
            throw new InternalServerErrorException();
        }
    }

    @GET
    @Path(URI_RECIEVED_DROPID_NUMBER)
    public String getRecieved(@PathParam("dropId") String dropId,
                              @PathParam("number") int number) {
        boolean found = false;
        try {
            log.debug("Called getDropCount");
            DropUnitEndpoint endpoint = dropUnitService.lookupEndpoint(dropId);
            if (endpoint != null) {
                found = true;
                if ((0 < number)
                        && (number <= endpoint.getReceivedSize())) {
                    return endpoint.getReceived(number).getBody();
                }
            }
        } catch (Exception e) {
            log.warn("Failure generating response getDropCount", e);
        }
        if (found) {
            throw new DropUnitNotFound("could not find endpoint:" + dropId);
        } else {
            throw new InternalServerErrorException();
        }
    }
}