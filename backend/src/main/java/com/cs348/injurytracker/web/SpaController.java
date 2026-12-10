package com.cs348.injurytracker.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// sends page refreshes on /injuries and /report back to the Angular app
@Controller
public class SpaController {

    @GetMapping({"/injuries", "/report"})
    public String spa() {
        return "forward:/index.html";
    }
}
