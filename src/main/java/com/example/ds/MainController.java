package com.example.ds;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.atomic.AtomicInteger;

@RestController
public class MainController {
    private static final AtomicInteger counter = new AtomicInteger(0);

    @PostMapping(path = "/inc")
    public int inc() {
        return counter.incrementAndGet();
    }

    @GetMapping(path = "/count")
    public int count() {
        return counter.get();
    }
}
