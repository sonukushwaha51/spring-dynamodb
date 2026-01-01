package com.spring.boot.labs.spring.dynamodb.repository;

import com.spring.boot.labs.spring.dynamodb.model.NotificationEntity;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;

import java.time.Instant;
import java.util.List;
import java.util.stream.Stream;


@Repository
public class NotificationRepository {

    private final DynamoDbEnhancedClient dynamoDbEnhancedClient;

    private final DynamoDbTable<NotificationEntity> dynamoDbTable;

    public NotificationRepository(DynamoDbEnhancedClient dynamoDbEnhancedClient, DynamoDbTable<NotificationEntity> dynamoDbTable) {
        this.dynamoDbEnhancedClient = dynamoDbEnhancedClient;
        this.dynamoDbTable = dynamoDbTable;
    }

    public void addNotification(NotificationEntity notificationEntity) {
        dynamoDbTable.putItem(notificationEntity);
    }

    public List<NotificationEntity> getNotificationsForDateRange(String userId, String startDate, String endDate) {
        QueryConditional queryConditional;
        if (startDate == null || endDate == null) {
            queryConditional = QueryConditional.keyEqualTo(
                    Key.builder().partitionValue(userId).build());
        } else {
            queryConditional = QueryConditional.sortBetween(
                    Key.builder().partitionValue(userId).sortValue(startDate).build(),
                    Key.builder().partitionValue(userId).sortValue(endDate).build());
        }

        Stream<NotificationEntity> notificationEntity = dynamoDbTable.query(queryConditional).items().stream().limit(10);
        return notificationEntity.toList();
    }

    public NotificationEntity getNotification(String userId, Instant date) {
        NotificationEntity entity = dynamoDbTable.getItem(Key.builder()
                .partitionValue(userId)
                .sortValue(String.valueOf(date))
                .build());
        return entity;
    }
}
