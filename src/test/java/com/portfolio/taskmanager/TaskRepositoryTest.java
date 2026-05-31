package com.portfolio.taskmanager;

import com.portfolio.taskmanager.model.Priority;
import com.portfolio.taskmanager.model.Task;
import com.portfolio.taskmanager.model.TaskStatus;
import com.portfolio.taskmanager.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class TaskRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private TaskRepository taskRepository;

    @BeforeEach
    void setUp() {
        entityManager.persist(task("Fix login bug", TaskStatus.IN_PROGRESS, Priority.HIGH));
        entityManager.persist(task("Write documentation", TaskStatus.PENDING, Priority.LOW));
        entityManager.persist(task("Deploy to staging", TaskStatus.DONE, Priority.HIGH));
        entityManager.persist(task("Fix payment bug", TaskStatus.IN_PROGRESS, Priority.MEDIUM));
        entityManager.flush();
    }

    @Nested
    class FindByStatus {

        @Test
        void returnsOnlyMatchingStatus() {
            List<Task> result = taskRepository.findByStatus(TaskStatus.IN_PROGRESS);
            assertThat(result).hasSize(2)
                    .extracting(Task::getStatus)
                    .containsOnly(TaskStatus.IN_PROGRESS);
        }

        @Test
        void returnsEmptyList_whenNoMatch() {
            List<Task> result = taskRepository.findByStatus(TaskStatus.CANCELLED);
            assertThat(result).isEmpty();
        }
    }

    @Nested
    class FindByPriority {

        @Test
        void returnsOnlyMatchingPriority() {
            List<Task> result = taskRepository.findByPriority(Priority.HIGH);
            assertThat(result).hasSize(2)
                    .extracting(Task::getPriority)
                    .containsOnly(Priority.HIGH);
        }
    }

    @Nested
    class FindByStatusAndPriority {

        @Test
        void returnsCombinedFilter() {
            List<Task> result = taskRepository.findByStatusAndPriority(TaskStatus.IN_PROGRESS, Priority.HIGH);
            assertThat(result).hasSize(1)
                    .first()
                    .extracting(Task::getTitle)
                    .isEqualTo("Fix login bug");
        }

        @Test
        void returnsEmpty_whenNoCombinationMatches() {
            List<Task> result = taskRepository.findByStatusAndPriority(TaskStatus.DONE, Priority.LOW);
            assertThat(result).isEmpty();
        }
    }

    @Nested
    class FindByTitleContaining {

        @Test
        void findsByPartialTitle_caseInsensitive() {
            List<Task> result = taskRepository.findByTitleContainingIgnoreCase("fix");
            assertThat(result).hasSize(2)
                    .extracting(Task::getTitle)
                    .allMatch(title -> title.toLowerCase().contains("fix"));
        }

        @Test
        void returnsEmpty_whenNoTitleMatches() {
            List<Task> result = taskRepository.findByTitleContainingIgnoreCase("xyz123");
            assertThat(result).isEmpty();
        }

        @Test
        void isCaseInsensitive() {
            assertThat(taskRepository.findByTitleContainingIgnoreCase("FIX"))
                    .hasSameSizeAs(taskRepository.findByTitleContainingIgnoreCase("fix"));
        }
    }

    @Nested
    class Persistence {

        @Test
        void setsCreatedAtAutomatically() {
            Task task = taskRepository.findAll().get(0);
            assertThat(task.getCreatedAt()).isNotNull();
        }

        @Test
        void setsUpdatedAtAutomatically() {
            Task task = taskRepository.findAll().get(0);
            assertThat(task.getUpdatedAt()).isNotNull();
        }

        @Test
        void generatesIdOnPersist() {
            Task task = task("No ID yet", TaskStatus.PENDING, Priority.LOW);
            Task saved = taskRepository.save(task);
            assertThat(saved.getId()).isNotNull().isPositive();
        }
    }

    private Task task(String title, TaskStatus status, Priority priority) {
        return Task.builder()
                .title(title)
                .status(status)
                .priority(priority)
                .build();
    }
}
