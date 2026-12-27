package com.mahesh.mentee_connect.controller;

import com.mahesh.mentee_connect.model.DirectMessage;
import com.mahesh.mentee_connect.service.ContactDirectory;
import com.mahesh.mentee_connect.security.services.UserDetailsImpl;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.*;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.List;
import static org.springframework.data.mongodb.core.query.Criteria.where;

@RestController
@RequestMapping("/messages")
public record MessagesController(ContactDirectory directory, MongoTemplate db) {
    public record Body(String text) {}

    @GetMapping
    public List<ContactDirectory.Contact> contacts(@AuthenticationPrincipal UserDetailsImpl me) {
        return directory.contacts(me.getId());
    }

    @GetMapping("/{peer}")
    public ResponseEntity<List<DirectMessage>> history(@AuthenticationPrincipal UserDetailsImpl me,
            @PathVariable String peer, @RequestParam(required=false) String before) {
        String id = me.getId();
        if (!directory.canMessage(id, peer)) return ResponseEntity.status(403).build();
        var filter = where("thread").is(DirectMessage.threadOf(id, peer));
        if (before != null) filter.and("_id").lt(before);
        var query = Query.query(filter).with(Sort.by(Sort.Direction.DESC, "_id")).limit(50);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(db.find(query, DirectMessage.class));
    }

    @PostMapping("/{peer}")
    public ResponseEntity<DirectMessage> send(@AuthenticationPrincipal UserDetailsImpl me,
            @PathVariable String peer, @RequestBody Body body) {
        String id = me.getId();
        if (!directory.canMessage(id, peer)) return ResponseEntity.status(403).build();
        if (body.text() == null || body.text().isBlank() || body.text().length() > 4000)
            return ResponseEntity.badRequest().build();
        var saved = db.insert(new DirectMessage(null, DirectMessage.threadOf(id, peer),
                id, peer, body.text().strip(), Instant.now(), false));
        return ResponseEntity.status(201).body(saved);
    }
}
