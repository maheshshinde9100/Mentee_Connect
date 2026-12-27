package com.mahesh.mentee_connect.controller;

import com.mahesh.mentee_connect.model.*;
import com.mahesh.mentee_connect.repository.*;
import com.mahesh.mentee_connect.security.services.UserDetailsImpl;
import com.mahesh.mentee_connect.service.ContactDirectory;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MessagesControllerTest {
    @Test void threadIsSymmetric() {
        assertEquals(DirectMessage.threadOf("a","b"),DirectMessage.threadOf("b","a"));
        assertNotEquals(DirectMessage.threadOf("a","b"),DirectMessage.threadOf("a","c"));
    }
    @Test void reassignmentAndDeactivationTakeEffectImmediately() {
        var students = mock(StudentRepository.class);
        var mentor = new Mentor();
        mentor.setId("mentor");
        var student = new Student();
        student.setAssignedMentor(mentor);
        when(students.findById("student")).thenReturn(Optional.of(student));
        var directory = new ContactDirectory(mock(AdminRepository.class), mock(MentorRepository.class), students);
        assertTrue(directory.canMessage("mentor","student"));
        assertTrue(directory.canCall("student","mentor"));
        assertFalse(directory.canCall("student","other"));
        mentor.setActive(false);
        assertFalse(directory.canMessage("mentor","student"));
        student.setAssignedMentor(null);
        assertFalse(directory.canCall("mentor","student"));
    }
    @Test void unauthorizedAccessStopsBeforeStorage() {
        var directory = mock(ContactDirectory.class);
        var controller = new MessagesController(directory,null,null);
        var me = mock(UserDetailsImpl.class);
        when(me.getId()).thenReturn("student");
        assertEquals(403, controller.history(me,"other",null).getStatusCode().value());
        assertEquals(403, controller.send(me,"other",new MessagesController.Body("hi")).getStatusCode().value());
        assertEquals(403, controller.read(me,"other","cursor").getStatusCode().value());
        when(directory.canMessage("student","mentor")).thenReturn(true);
        assertEquals(400, controller.send(me,"mentor",new MessagesController.Body(" ")).getStatusCode().value());
    }
}
