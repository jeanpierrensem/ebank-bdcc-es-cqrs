package com.es.cqrs.ebankcommandservice.controllers;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.stream.Stream;

@RestController
public class EventStoreController {
    private final EventStore eventStore;

    public EventStoreController(EventStore eventStore) {
        this.eventStore = eventStore;
    }

    @GetMapping("/eventstore/{accountId}")
    public Stream eventStoreStream(@PathVariable("accountId") String id){
        //consuter tous les évènements concernant cet aggregat
        return eventStore.readEvents(id).asStream();
    }
}
