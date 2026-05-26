package com.example.stockmarket.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/chaos")
public class ChaosController {

    /**
     * Kills the current JVM process.
     * Sends 200 response first, then halts the JVM after a short delay 50ms
     * to give the response time to flush to the client.
     */
    @PostMapping
    public ResponseEntity<Void> chaos() {
        log.warn("CHAOS endpoint invoked - JVM will halt in ~50ms");

        Thread haltThread = new Thread(() -> {
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            Runtime.getRuntime().halt(1);
        });
        haltThread.setDaemon(true);
        haltThread.start();

        return ResponseEntity.ok().build();
    }
}
