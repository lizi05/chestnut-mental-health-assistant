package com.example.aispringboot.controller;

import com.example.aispringboot.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/api")
@RestController
public class Test {
    @GetMapping("/test")
    public Result<String> test() {
        Result<String> result = new Result();

        return Result.ok("hello world");
    }
}
