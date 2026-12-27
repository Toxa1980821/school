package ru.hogwarts.school.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import ru.hogwarts.school.model.Student;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@SuppressWarnings("removal")
class StudentControllerRestTemplateTest {

    @LocalServerPort
    private int port;
    private final TestRestTemplate restTemplate = new TestRestTemplate();

    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    private Student createStudent(String name, int age) {
        ResponseEntity<Student> response = restTemplate.postForEntity(
                url("/student"), new Student(name, age), Student.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        return response.getBody();
    }

    @Test
    void createStudent() {
        Student created = createStudent("Седрик Диггори", 17);

        assertThat(created).isNotNull();
        assertThat(created.getId()).isPositive();
        assertThat(created.getName()).isEqualTo("Седрик Диггори");
        assertThat(created.getAge()).isEqualTo(17);
    }

    @Test
    void getStudent() {
        Student created = createStudent("Гарри Поттер", 11);

        ResponseEntity<Student> response = restTemplate.getForEntity(
                url("/student/" + created.getId()), Student.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Гарри Поттер");
    }

    @Test
    void updateStudent() {
        Student created = createStudent("Рон", 10);
        created.setAge(11);

        ResponseEntity<Student> response = restTemplate.exchange(
                url("/student"), HttpMethod.PUT, new HttpEntity<>(created), Student.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getAge()).isEqualTo(11);
    }

    @Test
    void deleteStudent() {
        Student created = createStudent("Драко", 12);

        ResponseEntity<Void> deleteResponse = restTemplate.exchange(
                url("/student/" + created.getId()), HttpMethod.DELETE, HttpEntity.EMPTY, Void.class);
        assertThat(deleteResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

        ResponseEntity<String> getResponse = restTemplate.getForEntity(
                url("/student/" + created.getId()), String.class);
        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void filterByAge() {
        Student harry = createStudent("Гарри тест", 11);
        Student cedric = createStudent("Седрик тест", 17);

        ResponseEntity<List> response = restTemplate.getForEntity(
                url("/student/age-between?from=11&to=12"), List.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().toString()).contains(String.valueOf(harry.getId()));
        assertThat(response.getBody().toString()).doesNotContain(String.valueOf(cedric.getId()));
    }

    @Test
    void getStudentNotFound() { // негативный кейс
        ResponseEntity<String> response = restTemplate.getForEntity(
                url("/student/000000"), String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}

