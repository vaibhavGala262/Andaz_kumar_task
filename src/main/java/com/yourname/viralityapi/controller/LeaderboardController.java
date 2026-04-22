package com.yourname.viralityapi.controller;

import com.yourname.viralityapi.dto.ApiResponse;
import com.yourname.viralityapi.dto.PostDto;
import com.yourname.viralityapi.service.ViralityService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/leaderboard")
@RequiredArgsConstructor
public class LeaderboardController {

    private final ViralityService viralityService;

    @GetMapping
    public ApiResponse<List<PostDto>> getLeaderboard(@RequestParam(defaultValue = "10") int top) {
        return ApiResponse.success(viralityService.getTopLeaderboard(top), "Leaderboard fetched successfully");
    }
}
