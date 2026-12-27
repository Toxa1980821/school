package ru.hogwarts.school.controller;

import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.service.StudentService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StudentController.class)
class StudentControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentService studentService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createStudent() throws Exception {
        Student student = new Student("Гарри", 11);
        student.setId(1L);
        when(studentService.createStudent(any(Student.class))).thenReturn(student);


        mockMvc.perform(post("/student")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(student)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Гарри"))
                .andExpect(jsonPath("$.age").value(11));
    }

    @Test
    void getStudent() throws Exception {
        Student student = new Student("Гарри", 11);
        student.setId(1L);
        when(studentService.findStudent(1L)).thenReturn(student);

        mockMvc.perform(get("/student/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Гарри"));
    }

    @Test
    void getStudentNotFound() throws Exception { // негативный кейс 404
        when(studentService.findStudent(-1L)).thenReturn(null);

        mockMvc.perform(get("/student/-1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateStudent() throws Exception {
        Student updated = new Student("Гарри", 12);
        updated.setId(1L);
        when(studentService.editStudent(any(Student.class))).thenReturn(updated);


        mockMvc.perform(put("/student")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.age").value(12));
    }

    @Test
    void deleteStudent() throws Exception {
        doNothing().when(studentService).deleteStudent(1L);

        mockMvc.perform(delete("/student/1"))
                .andExpect(status().isOk());

        verify(studentService).deleteStudent(1L);
    }

    @Test
    void filterByAge() throws Exception {
        Student student = new Student("Гарри", 11);
        student.setId(1L);
        when(studentService.findByAge(11)).thenReturn(List.of(student));

        mockMvc.perform(get("/student").param("age", "11"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Гарри"));
    }

    @Test
    void getByAgeBetween() throws Exception {
        Student student = new Student("Гарри", 11);
        student.setId(1L);
        when(studentService.getByAgeBetween(11, 12)).thenReturn(List.of(student));

        mockMvc.perform(get("/student/age-between")
                        .param("from", "11")
                        .param("to", "12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Гарри"));
    }
}
