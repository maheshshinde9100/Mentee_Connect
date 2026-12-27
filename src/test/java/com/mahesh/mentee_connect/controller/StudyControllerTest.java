package com.mahesh.mentee_connect.controller;
import com.mahesh.mentee_connect.security.services.UserDetailsImpl;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.List;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

class StudyControllerTest {
    @Test void similarity() {
        float[] a = {1,0};
        assertEquals(1, StudyController.cosine(a,new float[]{2,0}));
        assertEquals(0, StudyController.cosine(a,new float[]{0,1}));
        assertEquals(0, StudyController.cosine(a,new float[]{0,0}));
        assertEquals(-1, StudyController.cosine(a,new float[]{-1,0}));
    }
    @Test void restrictStudent() {
        var controller = new StudyController(null,null,null,"");
        var user = mock(UserDetailsImpl.class);
        when(user.getId()).thenReturn("student");
        doReturn(List.of(new SimpleGrantedAuthority("ROLE_STUDENT"))).when(user).getAuthorities();
        var input = new StudyController.Input("title","body");
        assertEquals(403,assertThrows(ResponseStatusException.class,()->controller.notes(user,input)).getStatusCode().value());
        assertEquals(403,assertThrows(ResponseStatusException.class,()->controller.publish(user,input)).getStatusCode().value());
        assertEquals(503,assertThrows(ResponseStatusException.class,()->controller.ask(user,input)).getStatusCode().value());
    }
}
