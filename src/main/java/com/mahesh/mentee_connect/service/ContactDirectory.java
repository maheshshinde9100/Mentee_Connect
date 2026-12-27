package com.mahesh.mentee_connect.service;

import com.mahesh.mentee_connect.model.User;
import com.mahesh.mentee_connect.repository.*;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Stream;

@Service
public record ContactDirectory(AdminRepository admins, MentorRepository mentors, StudentRepository students) {
    public record Contact(String id, String name, String role) {}

    public List<Contact> contacts(String id) {
        Stream<? extends User> people;
        if (admins.findById(id).filter(User::isActive).isPresent()) {
            people = Stream.concat(mentors.findAll().stream(), students.findAll().stream());
        } else if (mentors.findById(id).filter(User::isActive).isPresent()) {
            people = Stream.concat(admins.findAll().stream(), students.findByAssignedMentorId(new ObjectId(id)).stream());
        } else {
            var student = students.findById(id).filter(User::isActive);
            if (student.isEmpty()) return List.of();
            people = Stream.concat(admins.findAll().stream(), student.map(s -> s.getAssignedMentor()).stream());
        }
        return people.filter(User::isActive).filter(u -> u.getRole() != null)
                .map(u -> new Contact(u.getId(), u.getFirstName()+" "+u.getLastName(),
                        u.getRole().name().replace("ROLE_", "")))
                .sorted(Comparator.comparing(Contact::name)).toList();
    }

    public boolean canCall(String from, String to) {
        if (from == null || to == null || from.equals(to)) return false;
        var student = students.findById(from);
        String mentorId = student.isPresent() ? to : from;
        if (student.isEmpty()) student = students.findById(to);
        return student.filter(User::isActive).map(s -> s.getAssignedMentor())
                .filter(User::isActive).filter(m -> mentorId.equals(m.getId())).isPresent();
    }

    public boolean canMessage(String from, String to) {
        if (from.equals(to)) return false;
        if (admins.findById(from).filter(User::isActive).isPresent()) return activeMember(to);
        if (admins.findById(to).filter(User::isActive).isPresent()) return activeMember(from);
        return canCall(from, to);
    }

    private boolean activeMember(String id) {
        return students.findById(id).filter(User::isActive).isPresent()
                || mentors.findById(id).filter(User::isActive).isPresent();
    }
}
