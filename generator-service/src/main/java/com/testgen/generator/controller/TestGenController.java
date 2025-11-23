package com.testgen.generator.controller;

import com.testgen.models.ProblemSpec;
import com.testgen.models.GeneratedSuite;
import com.testgen.generator.service.LLMService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;

@RestController
@RequestMapping("/api/v1/generate")
public class TestGenController {
    @Autowired
    private LLMService llmService;

    @PostMapping("/from-problem")
    public ResponseEntity<?> generate(@RequestBody ProblemSpec spec) {
        try {
            GeneratedSuite suite = llmService.generateTestcases(spec);
            return ResponseEntity.ok(suite);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(java.util.Map.of("error", e.getMessage()));
        }
    }
}
