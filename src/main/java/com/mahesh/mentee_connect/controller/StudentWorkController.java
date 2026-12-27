package com.mahesh.mentee_connect.controller;

import com.mahesh.mentee_connect.model.*;
import com.mahesh.mentee_connect.repository.*;
import com.mahesh.mentee_connect.security.services.UserDetailsImpl;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.time.*;
import java.util.List;
import static org.springframework.data.mongodb.core.query.Criteria.where;

@RestController
@RequestMapping("/work")
@PreAuthorize("hasRole('STUDENT')")
public class StudentWorkController {
    private final MongoTemplate db;
    private final MenteeTaskRepository tasks;
    private final MentorUpdateRepository updates;

    public StudentWorkController(MongoTemplate db, MenteeTaskRepository tasks, MentorUpdateRepository updates) {
        this.db = db;
        this.tasks = tasks;
        this.updates = updates;
    }

    record Notice(String id, String title, String content, List<String> links, LocalDateTime createdAt) {}
    record Session(String id, LocalDate date, String topic, MenteeAttendance.AttendanceStatus status) {}
    record Work(List<MenteeTask> tasks, List<Notice> updates, List<Session> attendance) {}

    @GetMapping
    public Work work(@AuthenticationPrincipal UserDetailsImpl user) {
        String id = user.getId();
        var notices = updates.findByStudentId(id).stream().map(u -> new Notice(u.getId(), u.getTitle(),
                u.getContent(), u.getAttachmentUrls(), u.getCreatedAt())).toList();
        var records = db.find(Query.query(where("studentAttendance." + id).exists(true)), MenteeAttendance.class);
        var sessions = records.stream().map(r -> new Session(r.getId(), r.getDate(), r.getSessionTopic(),
                r.getStudentStatus(id))).toList();
        return new Work(tasks.findByStudentId(id), notices, sessions);
    }
}
