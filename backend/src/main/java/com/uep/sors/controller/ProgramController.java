package com.uep.sors.controller;

import com.uep.sors.dto.ApiResponse;
import com.uep.sors.validation.UepPrograms;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/** Official UEP programs by college, for the program drop-downs (public; same list the server accepts). */
@RestController
@RequestMapping("/api/programs")
public class ProgramController {

    public record College(String college, List<String> programs) { }

    @GetMapping
    public ApiResponse<List<College>> programs() {
        List<College> colleges = UepPrograms.BY_COLLEGE.entrySet().stream()
                .map((Map.Entry<String, List<String>> e) -> new College(e.getKey(), e.getValue()))
                .toList();
        return new ApiResponse<>(true, "Official UEP degree programs", colleges);
    }
}
