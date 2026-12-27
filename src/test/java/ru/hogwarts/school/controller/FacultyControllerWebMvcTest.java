package ru.hogwarts.school.controller;

import ru.hogwarts.school.model.Student;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.service.FacultyService;
import ru.hogwarts.school.service.StudentService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FacultyController.class)
class FacultyControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FacultyService facultyService;

    @MockitoBean
    private StudentService studentService;

    @Autowired
    private ObjectMapper objectMapper;

    private Faculty newFaculty(String name, String color) {
        Faculty faculty = new Faculty();
        faculty.setName(name);
        faculty.setColor(color);
        return faculty;
    }

    @Test
    void createFaculty() throws Exception {
        Faculty faculty = newFaculty("Гриффиндор", "красный");
        faculty.setId(1L);
        when(facultyService.createFaculty(any(Faculty.class))).thenReturn(faculty);

        mockMvc.perform(post("/faculty")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(faculty)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Гриффиндор"))
                .andExpect(jsonPath("$.color").value("красный"));
    }

    @Test
    void getFaculty() throws Exception {
        Faculty faculty = newFaculty("Слизерин", "зелёный");
        faculty.setId(1L);
        when(facultyService.findFaculty(1L)).thenReturn(faculty);

        mockMvc.perform(get("/faculty/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Слизерин"));
    }

    @Test
    void getFacultyNotFound() throws Exception { // негативный кейс 404
        when(facultyService.findFaculty(-1L)).thenReturn(null);

        mockMvc.perform(get("/faculty/-1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateFaculty() throws Exception {
        Faculty faculty = newFaculty("Когтевран-2", "бронзовый");
        faculty.setId(1L);
        when(facultyService.editFaculty(any(Faculty.class))).thenReturn(faculty);

        mockMvc.perform(put("/faculty")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(faculty)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Когтевран-2"));
    }

    @Test
    void deleteFaculty() throws Exception {
        doNothing().when(facultyService).deleteFaculty(1L);

        mockMvc.perform(delete("/faculty/1"))
                .andExpect(status().isOk());

        verify(facultyService).deleteFaculty(1L);
    }

    @Test
    void filterByColor() throws Exception {
        Faculty faculty = newFaculty("Тест-фиолетовый", "фиолетовый");
        faculty.setId(1L);
        when(facultyService.findByColor("фиолетовый")).thenReturn(List.of(faculty));


        mockMvc.perform(get("/faculty").param("color", "фиолетовый"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Тест-фиолетовый"));
    }

    @Test
    void searchByNameOrColor() throws Exception {
        Faculty faculty = newFaculty("Пуффендуй-тест", "жёлтый");
        faculty.setId(1L);
        when(facultyService.search("Пуффендуй")).thenReturn(List.of(faculty));

        mockMvc.perform(get("/faculty/search").param("string", "Пуффендуй"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Пуффендуй-тест"));
    }

    @Test
    void getStudentsOfFaculty() throws Exception {
        Student student = new Student("Гарри", 11);
        student.setId(1L);
        when(facultyService.getStudentsByFaculty(1L)).thenReturn(List.of(student));


        mockMvc.perform(get("/faculty/1/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Гарри"));
    }
}
