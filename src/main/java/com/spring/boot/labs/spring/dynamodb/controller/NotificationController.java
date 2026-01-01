package com.spring.boot.labs.spring.dynamodb.controller;

import com.spring.boot.labs.spring.dynamodb.model.NotificationCreationResponse;
import com.spring.boot.labs.spring.dynamodb.model.NotificationEntity;
import com.spring.boot.labs.spring.dynamodb.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/v1")
public class NotificationController {

    @Autowired
    NotificationService notificationService;

    @PostMapping("/notification")
    public ResponseEntity<NotificationCreationResponse> saveNotification(@RequestBody NotificationEntity notificationEntity) {
        notificationService.save(notificationEntity);
        NotificationCreationResponse response = new NotificationCreationResponse();
        response.setTimestamp(Instant.now().toEpochMilli());
        response.setEventId(notificationEntity.getEventId());
        response.setMessage("Notification saved successfully");
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/list-notifications")
    public ResponseEntity<List<NotificationEntity>> getAllNotificationsForUser(@RequestParam(name = "userId", required = true) String userId,
                                                                               @RequestParam(name = "startDate", required = false) String startDate,
                                                                               @RequestParam(name = "endDate", required = false) String endDate) {

        List<NotificationEntity> notificationEntities = notificationService.getAllNotificationsForUser(userId, startDate, endDate);
        return new ResponseEntity<>(notificationEntities, HttpStatus.OK);
    }
}
