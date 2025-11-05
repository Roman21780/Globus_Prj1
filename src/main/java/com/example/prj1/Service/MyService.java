package com.example.prj1.Service;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class MyService {
    public void executeTask() {
        System.out.println("Task executed at " + LocalDateTime.now());
    }
}
