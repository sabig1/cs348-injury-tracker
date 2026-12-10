package com.cs348.injurytracker.web;

import com.cs348.injurytracker.dao.InjuryDao;
import com.cs348.injurytracker.model.InjuryDetail;
import com.cs348.injurytracker.model.InjuryRequest;
import com.cs348.injurytracker.model.InjuryRow;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/injuries")
public class InjuryController {

    private final InjuryDao injuryDao;

    public InjuryController(InjuryDao injuryDao) {
        this.injuryDao = injuryDao;
    }

    @GetMapping
    public List<InjuryRow> list() {
        return injuryDao.findAll();
    }

    @GetMapping("/{injuryId}")
    public InjuryDetail get(@PathVariable int injuryId) {
        return injuryDao.findDetail(injuryId).orElseThrow(() -> notFound(injuryId));
    }

    @PostMapping
    public ResponseEntity<InjuryDetail> create(@Valid @RequestBody InjuryRequest request) {
        int injuryId = injuryDao.create(request);
        InjuryDetail created = injuryDao.findDetail(injuryId).orElseThrow(() -> notFound(injuryId));
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{injuryId}")
    public InjuryDetail update(@PathVariable int injuryId,
                               @Valid @RequestBody InjuryRequest request) {
        if (!injuryDao.update(injuryId, request)) {
            throw notFound(injuryId);
        }
        return injuryDao.findDetail(injuryId).orElseThrow(() -> notFound(injuryId));
    }

    @DeleteMapping("/{injuryId}")
    public ResponseEntity<Void> delete(@PathVariable int injuryId) {
        if (!injuryDao.delete(injuryId)) {
            throw notFound(injuryId);
        }
        return ResponseEntity.noContent().build();
    }

    private ResponseStatusException notFound(int injuryId) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "No injury with id " + injuryId);
    }
}
