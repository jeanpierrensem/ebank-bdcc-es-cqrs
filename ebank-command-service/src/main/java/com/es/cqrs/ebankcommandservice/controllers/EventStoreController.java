package com.es.cqrs.ebankcommandservice.controllers;
import lombok.AllArgsConstructor;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.stream.Stream;

@RestController
@AllArgsConstructor
public class EventStoreController {
    private final EventStore eventStore;


    @GetMapping("/eventstore/{accountId}")
    public Stream eventStoreStream(@PathVariable("accountId") String id){
        //consulter tous les évènements concernant cet aggregat
        return this.eventStore.readEvents(id).asStream();
    }
}
