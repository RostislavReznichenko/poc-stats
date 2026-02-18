package com.poc.transactions.controller;

import com.poc.transactions.generator.LoadGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/load")
@RequiredArgsConstructor
public class LoadController {

    private final LoadGenerator loadGenerator;

    @PostMapping("/start")
    public String start(@RequestParam(defaultValue = "-1") int limit) {
        loadGenerator.startLoad(limit);
        return "Load generator started";
    }

    @PostMapping("/stop")
    public String stop() {
        loadGenerator.stopLoad();
        return "Load generator stopped";
    }
}
