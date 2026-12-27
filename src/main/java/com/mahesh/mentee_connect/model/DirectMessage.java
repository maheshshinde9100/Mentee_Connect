package com.mahesh.mentee_connect.model;

import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.Instant;

@Document("direct_messages")
@CompoundIndex(name="conversation_history", def="{'thread':1, '_id':-1}")
@CompoundIndex(name="unread_by_sender", def="{'recipient':1,'read':1,'sender':1}")
public record DirectMessage(String id, String thread, String sender, String recipient,
                            String text, Instant sentAt, boolean read) {
    public static String threadOf(String a, String b) {
        return a.compareTo(b) < 0 ? a + ":" + b : b + ":" + a;
    }
}
