package com.cs348.injurytracker.web;

import com.cs348.injurytracker.dao.LookupDao;
import com.cs348.injurytracker.model.LookupBundle;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/lookups")
public class LookupController {

    private final LookupDao lookupDao;

    public LookupController(LookupDao lookupDao) {
        this.lookupDao = lookupDao;
    }

    @GetMapping
    public LookupBundle all() {
        return lookupDao.findAll();
    }
}
