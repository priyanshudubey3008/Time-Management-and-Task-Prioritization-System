package com.timemanager.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.timemanager.model.Task;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class PriorityServiceTest {

    @Test
    void calculateAndSort_ordersTasksFromHighestToLowestScore() {
        Task low = new Task(1, 1, "Low", "", LocalDate.now().plusDays(60), "LOW", null, "PENDING", 0);
        Task urgent = new Task(2, 1, "Urgent", "", LocalDate.now(), "HIGH", null, "PENDING", 0);
        Task medium = new Task(3, 1, "Medium", "", LocalDate.now().plusDays(10), "MEDIUM", null, "PENDING", 0);

        List<Task> tasks = new ArrayList<>(List.of(low, urgent, medium));
        new PriorityService().calculateAndSort(tasks);

        assertEquals("Urgent", tasks.get(0).getTaskName());
        assertEquals("Medium", tasks.get(1).getTaskName());
        assertEquals("Low", tasks.get(2).getTaskName());
    }

    @Test
    void calculateAndSort_storesScoreOnEachTask() {
        Task urgent = new Task(1, 1, "Urgent", "", LocalDate.now(), "HIGH", null, "PENDING", 0);
        List<Task> tasks = new ArrayList<>(List.of(urgent));

        new PriorityService().calculateAndSort(tasks);

        assertEquals(100.0, urgent.getPriorityScore(), 0.001);
    }
}
