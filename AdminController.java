package com.example.demo.controller;

import com.example.demo.model.Task;
import com.example.demo.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private TaskRepository taskRepository;

    @PostMapping("/assign-task")
    public String assignTask(@RequestBody Task task) {

        String adminEmail =
                SecurityContextHolder.getContext()
                        .getAuthentication()
                        .getName();

        task.setCreatedBy(adminEmail);
        task.setStatus("TODO");

        taskRepository.save(task);

        return "Task assigned successfully";
    }
}
