package com.cs348.injurytracker.web;

import com.cs348.injurytracker.dao.ReportDao;
import com.cs348.injurytracker.model.ReportFilter;
import com.cs348.injurytracker.model.ReportResponse;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/report")
public class ReportController {

    private final ReportDao reportDao;

    public ReportController(ReportDao reportDao) {
        this.reportDao = reportDao;
    }

    // every parameter is optional so one endpoint handles any combination
    @GetMapping
    public ReportResponse report(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(required = false) Integer sportId,
            @RequestParam(required = false) Integer teamId,
            @RequestParam(required = false) Integer bodyPartId,
            @RequestParam(required = false) Integer injuryTypeId,
            @RequestParam(required = false) Integer minSeverity,
            @RequestParam(required = false) String status) {

        ReportFilter filter = new ReportFilter(dateFrom, dateTo, sportId, teamId,
                bodyPartId, injuryTypeId, minSeverity, status);

        return reportDao.run(filter);
    }
}
