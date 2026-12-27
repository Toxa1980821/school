package ru.hogwarts.school.controller;

import org.junit.jupiter.api.Test;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import ru.hogwarts.school.model.Faculty;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@SuppressWarnings("removal")
class FacultyControllerRestTemplateTest {

    @LocalServerPort
    private int port;

    private final TestRestTemplate restTemplate = new TestRestTemplate();

    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    private Faculty newFaculty(String name, String color) {
        Faculty faculty = new Faculty();
        faculty.setName(name);
        faculty.setColor(color);
        return faculty;
    }

    private Faculty createFaculty(String name, String color) {
        ResponseEntity<Faculty> response = restTemplate.postForEntity(
                url("/faculty"), newFaculty(name, color), Faculty.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        return response.getBody();
    }

    @Test
    void createFaculty() {
        ResponseEntity<Faculty> response = restTemplate.postForEntity(
                url("/faculty"), newFaculty("Гриффиндор", "красный"), Faculty.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Гриффиндор");
        assertThat(response.getBody().getColor()).isEqualTo("красный");
    }

    @Test
    void getFaculty() {
        Faculty created = createFaculty("Слизерин", "зелёный");

        ResponseEntity<Faculty> response = restTemplate.getForEntity(
                url("/faculty/" + created.getId()), Faculty.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Слизерин");
    }

    @Test
    void getFacultyNotFound() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                url("/faculty/000000"), String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void updateFaculty() {
        Faculty created = createFaculty("Когтевран", "синий");
        created.setName("Когтевран-2");
        created.setColor("бронзовый");

        ResponseEntity<Faculty> response = restTemplate.exchange(
                url("/faculty"), HttpMethod.PUT,
                new HttpEntity<>(created), Faculty.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Когтевран-2");
    }

    @Test
    void deleteFaculty() {
        Faculty created = createFaculty("Пуффендуй", "жёлтый");

        ResponseEntity<Void> deleteResponse = restTemplate.exchange(
                url("/faculty/" + created.getId()), HttpMethod.DELETE,
                null, Void.class);
        assertThat(deleteResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

        ResponseEntity<String> check = restTemplate.getForEntity(
                url("/faculty/" + created.getId()), String.class);
        assertThat(check.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void filterByColor() {
        createFaculty("Тест-красный", "алый");
        Faculty target = createFaculty("Тест-фиолетовый", "фиолетовый");

        ResponseEntity<List> response = restTemplate.getForEntity(
                url("/faculty?color=фиолетовый"), List.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().toString()).contains(String.valueOf(target.getId()));
    }

    @Test
    void searchByNameOrColor() {
        createFaculty("Гриффиндор-тест", "красный");
        Faculty target = createFaculty("Пуффендуй-тест", "жёлтый");

        ResponseEntity<List> response = restTemplate.getForEntity(
                url("/faculty/search?string=Пуффендуй"), List.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().toString()).contains(String.valueOf(target.getId()));
    }

    @Test
    void getStudentsOfFaculty() {
        Faculty created = createFaculty("Тест-студенты", "серый");

        ResponseEntity<List> response = restTemplate.getForEntity(
                url("/faculty/" + created.getId() + "/students"), List.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }
}
