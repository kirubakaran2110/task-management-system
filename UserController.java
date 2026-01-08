package com.example.demo.controller;

import com.example.demo.model.Task;
import com.example.demo.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private TaskRepository taskRepository;

    // ✅ GET tasks for logged-in user
    @GetMapping("/tasks")
    public List<Task> getUserTasks() {

        String email =
                SecurityContextHolder.getContext()
                        .getAuthentication()
                        .getName();

        return taskRepository.findByAssignedTo(email);
    }
}
