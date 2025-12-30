package com.spring.boot.labs.spring.cassandra.service;

import com.spring.boot.labs.spring.cassandra.model.NotificationEntity;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Getter
@Slf4j
public class NotificationService {

    public List<NotificationEntity> getAllNotificationsForUser(String userId, String eventId) {
        return null;
    }

    public NotificationEntity save(NotificationEntity notificationEntity) {
        return null;
    }
}
