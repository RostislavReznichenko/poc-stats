package com.poc.transactions.controller;

import com.poc.transactions.dto.HistoryResponse;
import com.poc.transactions.service.HistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/history")
@RequiredArgsConstructor
public class HistoryController {

    private final HistoryService historyService;

    @GetMapping("/{account}")
    public ResponseEntity<HistoryResponse> getHistory(@PathVariable("account") String accountId) {
        return ResponseEntity.ok(historyService.getAccountHistory(accountId));
    }
}
