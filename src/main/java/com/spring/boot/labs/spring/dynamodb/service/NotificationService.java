package com.spring.boot.labs.spring.dynamodb.service;

import com.spring.boot.labs.spring.dynamodb.model.NotificationEntity;
import com.spring.boot.labs.spring.dynamodb.repository.NotificationRepository;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.List;

@Service
@Getter
@Slf4j
public class NotificationService {

    @Autowired
    NotificationRepository notificationRepository;

    public List<NotificationEntity> getAllNotificationsForUser(String userId, String startDate, String endDate) {
        if (startDate != null) {
            LocalDate localDate = LocalDate.parse(startDate);
            startDate = localDate.atStartOfDay().toInstant(ZoneOffset.UTC).toString();
            LocalDate localEndDate;
            if (endDate != null) {
                localEndDate = LocalDate.parse(endDate);
            } else {
                localEndDate = LocalDate.now();
            }
            endDate = localEndDate.atTime(LocalTime.now()).toInstant(ZoneOffset.UTC).toString();
        }
        return notificationRepository.getNotificationsForDateRange(userId, startDate, endDate);
    }

    public void save(NotificationEntity notificationEntity) {
        notificationRepository.addNotification(notificationEntity);
    }
}
