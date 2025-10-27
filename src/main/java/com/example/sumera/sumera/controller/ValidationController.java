package com.example.sumera.sumera.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * ValidationController stubbed out — validation endpoints disabled.
 *
 * This controller intentionally returns 404 for all validation routes so that
 * validator functionality is effectively removed without deleting code.
 */
@RestController
@RequestMapping("/api/validation")
public class ValidationController {

    @RequestMapping(path = "**")
    public ResponseEntity<?> disabled() {
        return ResponseEntity.notFound().build();
    }

}
