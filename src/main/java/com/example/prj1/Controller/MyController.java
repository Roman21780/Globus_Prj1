package com.example.prj1.Controller;

import com.example.prj1.Service.MyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@EnableScheduling
public class MyController {

    private final MyService myService;

    @Autowired
    public MyController(MyService myService) {
        this.myService = myService;
    }

    @GetMapping("/run-now")
    public String runNow() {
        myService.executeTask();
        return "Task executed now";
    }

    @Scheduled(fixedDelay = 60000)
    public void scheduledTask() {
        myService.executeTask();
    }
}
