package com.portfolio.taskmanager;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.taskmanager.controller.TaskController;
import com.portfolio.taskmanager.dto.TaskRequest;
import com.portfolio.taskmanager.dto.TaskResponse;
import com.portfolio.taskmanager.exception.GlobalExceptionHandler;
import com.portfolio.taskmanager.exception.TaskNotFoundException;
import com.portfolio.taskmanager.model.Priority;
import com.portfolio.taskmanager.model.TaskStatus;
import com.portfolio.taskmanager.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskController.class)
@Import(GlobalExceptionHandler.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TaskService taskService;

    private TaskResponse taskResponse;

    @BeforeEach
    void setUp() {
        taskResponse = new TaskResponse();
        taskResponse.setId(1L);
        taskResponse.setTitle("Write controller tests");
        taskResponse.setStatus(TaskStatus.PENDING);
        taskResponse.setPriority(Priority.HIGH);
        taskResponse.setCreatedAt(LocalDateTime.now());
        taskResponse.setUpdatedAt(LocalDateTime.now());
    }

    @Nested
    class GetAll {

        @Test
        void returns200_withListOfTasks() throws Exception {
            when(taskService.findAll(null, null)).thenReturn(List.of(taskResponse));

            mockMvc.perform(get("/api/tasks"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$[0].id").value(1))
                    .andExpect(jsonPath("$[0].title").value("Write controller tests"))
                    .andExpect(jsonPath("$[0].status").value("PENDING"));
        }

        @Test
        void passesStatusFilter_toService() throws Exception {
            when(taskService.findAll(TaskStatus.PENDING, null)).thenReturn(List.of(taskResponse));

            mockMvc.perform(get("/api/tasks").param("status", "PENDING"))
                    .andExpect(status().isOk());

            verify(taskService).findAll(TaskStatus.PENDING, null);
        }

        @Test
        void passesBothFilters_toService() throws Exception {
            when(taskService.findAll(TaskStatus.DONE, Priority.LOW)).thenReturn(List.of());

            mockMvc.perform(get("/api/tasks")
                            .param("status", "DONE")
                            .param("priority", "LOW"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isEmpty());

            verify(taskService).findAll(TaskStatus.DONE, Priority.LOW);
        }
    }

    @Nested
    class GetById {

        @Test
        void returns200_whenTaskExists() throws Exception {
            when(taskService.findById(1L)).thenReturn(taskResponse);

            mockMvc.perform(get("/api/tasks/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.title").value("Write controller tests"));
        }

        @Test
        void returns404_whenTaskNotFound() throws Exception {
            when(taskService.findById(99L)).thenThrow(new TaskNotFoundException(99L));

            mockMvc.perform(get("/api/tasks/99"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.error").exists());
        }
    }

    @Nested
    class Create {

        @Test
        void returns201_withCreatedTask() throws Exception {
            TaskRequest request = new TaskRequest();
            request.setTitle("New task");
            request.setPriority(Priority.MEDIUM);

            when(taskService.create(any(TaskRequest.class))).thenReturn(taskResponse);

            mockMvc.perform(post("/api/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(1));
        }

        @Test
        void returns400_whenTitleIsBlank() throws Exception {
            TaskRequest request = new TaskRequest();
            request.setTitle("");

            mockMvc.perform(post("/api/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors.title").exists());

            verify(taskService, never()).create(any());
        }

        @Test
        void returns400_whenTitleIsTooShort() throws Exception {
            TaskRequest request = new TaskRequest();
            request.setTitle("AB");

            mockMvc.perform(post("/api/tasks")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors.title").exists());
        }

        @Test
        void returns400_whenBodyIsMissing() throws Exception {
            mockMvc.perform(post("/api/tasks")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    class Update {

        @Test
        void returns200_withUpdatedTask() throws Exception {
            TaskRequest request = new TaskRequest();
            request.setTitle("Updated task");
            request.setStatus(TaskStatus.DONE);

            when(taskService.update(eq(1L), any(TaskRequest.class))).thenReturn(taskResponse);

            mockMvc.perform(put("/api/tasks/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk());
        }

        @Test
        void returns404_whenUpdatingNonExistentTask() throws Exception {
            TaskRequest request = new TaskRequest();
            request.setTitle("Updated task");

            when(taskService.update(eq(99L), any(TaskRequest.class)))
                    .thenThrow(new TaskNotFoundException(99L));

            mockMvc.perform(put("/api/tasks/99")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    class Delete {

        @Test
        void returns204_whenDeleted() throws Exception {
            doNothing().when(taskService).delete(1L);

            mockMvc.perform(delete("/api/tasks/1"))
                    .andExpect(status().isNoContent());
        }

        @Test
        void returns404_whenDeletingNonExistentTask() throws Exception {
            doThrow(new TaskNotFoundException(99L)).when(taskService).delete(99L);

            mockMvc.perform(delete("/api/tasks/99"))
                    .andExpect(status().isNotFound());
        }
    }
}
