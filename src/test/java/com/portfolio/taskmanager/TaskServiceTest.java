package com.portfolio.taskmanager;

import com.portfolio.taskmanager.dto.TaskRequest;
import com.portfolio.taskmanager.dto.TaskResponse;
import com.portfolio.taskmanager.exception.TaskNotFoundException;
import com.portfolio.taskmanager.model.Priority;
import com.portfolio.taskmanager.model.Task;
import com.portfolio.taskmanager.model.TaskStatus;
import com.portfolio.taskmanager.repository.TaskRepository;
import com.portfolio.taskmanager.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    private Task savedTask;

    @BeforeEach
    void setUp() {
        savedTask = Task.builder()
                .id(1L)
                .title("Write unit tests")
                .description("Cover service layer")
                .status(TaskStatus.PENDING)
                .priority(Priority.HIGH)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Nested
    class FindAll {

        @Test
        void withNoFilters_callsFindAll() {
            when(taskRepository.findAll()).thenReturn(List.of(savedTask));
            List<TaskResponse> result = taskService.findAll(null, null);
            assertThat(result).hasSize(1).first().extracting(TaskResponse::getTitle)
                    .isEqualTo("Write unit tests");
            verify(taskRepository).findAll();
            verifyNoMoreInteractions(taskRepository);
        }

        @Test
        void withStatusFilter_callsFindByStatus() {
            when(taskRepository.findByStatus(TaskStatus.PENDING)).thenReturn(List.of(savedTask));
            List<TaskResponse> result = taskService.findAll(TaskStatus.PENDING, null);
            assertThat(result).hasSize(1);
            verify(taskRepository).findByStatus(TaskStatus.PENDING);
        }

        @Test
        void withPriorityFilter_callsFindByPriority() {
            when(taskRepository.findByPriority(Priority.HIGH)).thenReturn(List.of(savedTask));
            List<TaskResponse> result = taskService.findAll(null, Priority.HIGH);
            assertThat(result).hasSize(1);
            verify(taskRepository).findByPriority(Priority.HIGH);
        }

        @Test
        void withBothFilters_callsFindByStatusAndPriority() {
            when(taskRepository.findByStatusAndPriority(TaskStatus.PENDING, Priority.HIGH))
                    .thenReturn(List.of(savedTask));
            List<TaskResponse> result = taskService.findAll(TaskStatus.PENDING, Priority.HIGH);
            assertThat(result).hasSize(1);
            verify(taskRepository).findByStatusAndPriority(TaskStatus.PENDING, Priority.HIGH);
        }

        @Test
        void returnsEmptyList_whenNoTasksExist() {
            when(taskRepository.findAll()).thenReturn(Collections.emptyList());
            assertThat(taskService.findAll(null, null)).isEmpty();
        }
    }

    @Nested
    class FindById {

        @Test
        void returnsTaskResponse_whenFound() {
            when(taskRepository.findById(1L)).thenReturn(Optional.of(savedTask));
            TaskResponse result = taskService.findById(1L);
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getTitle()).isEqualTo("Write unit tests");
        }

        @Test
        void throwsTaskNotFoundException_whenNotFound() {
            when(taskRepository.findById(99L)).thenReturn(Optional.empty());
            assertThatThrownBy(() -> taskService.findById(99L))
                    .isInstanceOf(TaskNotFoundException.class)
                    .hasMessageContaining("99");
        }
    }

    @Nested
    class Create {

        @Test
        void persistsTaskWithCorrectFields() {
            TaskRequest request = new TaskRequest();
            request.setTitle("Deploy to production");
            request.setDescription("Final step");
            request.setPriority(Priority.HIGH);
            request.setStatus(TaskStatus.IN_PROGRESS);

            when(taskRepository.save(any(Task.class))).thenReturn(savedTask);

            taskService.create(request);

            ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
            verify(taskRepository).save(captor.capture());

            Task captured = captor.getValue();
            assertThat(captured.getTitle()).isEqualTo("Deploy to production");
            assertThat(captured.getPriority()).isEqualTo(Priority.HIGH);
            assertThat(captured.getStatus()).isEqualTo(TaskStatus.IN_PROGRESS);
        }

        @Test
        void appliesDefaultStatus_whenNotProvided() {
            TaskRequest request = new TaskRequest();
            request.setTitle("New task");
            when(taskRepository.save(any(Task.class))).thenReturn(savedTask);

            taskService.create(request);

            ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
            verify(taskRepository).save(captor.capture());
            assertThat(captor.getValue().getStatus()).isEqualTo(TaskStatus.PENDING);
        }

        @Test
        void appliesDefaultPriority_whenNotProvided() {
            TaskRequest request = new TaskRequest();
            request.setTitle("New task");
            when(taskRepository.save(any(Task.class))).thenReturn(savedTask);

            taskService.create(request);

            ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
            verify(taskRepository).save(captor.capture());
            assertThat(captor.getValue().getPriority()).isEqualTo(Priority.MEDIUM);
        }
    }

    @Nested
    class Update {

        @Test
        void updatesAllFields() {
            TaskRequest request = new TaskRequest();
            request.setTitle("Updated title");
            request.setDescription("Updated description");
            request.setStatus(TaskStatus.DONE);
            request.setPriority(Priority.LOW);

            when(taskRepository.findById(1L)).thenReturn(Optional.of(savedTask));
            when(taskRepository.save(any(Task.class))).thenReturn(savedTask);

            taskService.update(1L, request);

            ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
            verify(taskRepository).save(captor.capture());

            Task updated = captor.getValue();
            assertThat(updated.getTitle()).isEqualTo("Updated title");
            assertThat(updated.getStatus()).isEqualTo(TaskStatus.DONE);
            assertThat(updated.getPriority()).isEqualTo(Priority.LOW);
        }

        @Test
        void throwsTaskNotFoundException_whenTaskDoesNotExist() {
            when(taskRepository.findById(99L)).thenReturn(Optional.empty());
            TaskRequest request = new TaskRequest();
            request.setTitle("Anything");
            assertThatThrownBy(() -> taskService.update(99L, request))
                    .isInstanceOf(TaskNotFoundException.class);
        }

        @ParameterizedTest
        @EnumSource(TaskStatus.class)
        void updatesStatus_forAllValidValues(TaskStatus status) {
            TaskRequest request = new TaskRequest();
            request.setTitle("Title");
            request.setStatus(status);

            when(taskRepository.findById(1L)).thenReturn(Optional.of(savedTask));
            when(taskRepository.save(any(Task.class))).thenReturn(savedTask);

            taskService.update(1L, request);

            ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
            verify(taskRepository).save(captor.capture());
            assertThat(captor.getValue().getStatus()).isEqualTo(status);
        }
    }

    @Nested
    class Delete {

        @Test
        void deletesTask_whenExists() {
            when(taskRepository.existsById(1L)).thenReturn(true);
            taskService.delete(1L);
            verify(taskRepository).deleteById(1L);
        }

        @Test
        void throwsTaskNotFoundException_whenNotExists() {
            when(taskRepository.existsById(99L)).thenReturn(false);
            assertThatThrownBy(() -> taskService.delete(99L))
                    .isInstanceOf(TaskNotFoundException.class)
                    .hasMessageContaining("99");
            verify(taskRepository, never()).deleteById(any());
        }
    }
}
