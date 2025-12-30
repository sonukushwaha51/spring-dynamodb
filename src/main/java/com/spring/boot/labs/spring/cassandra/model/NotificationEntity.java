package com.spring.boot.labs.spring.cassandra.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

import java.util.List;
import java.util.UUID;

@DynamoDbBean
@Data
@AllArgsConstructor
@NoArgsConstructor
public class NotificationEntity {

    private String userId;

    private String notificationId = UUID.randomUUID().toString();

    private String eventId;

    private Long timestamp;

    private List<Item> items;

    @DynamoDbPartitionKey
    @DynamoDbAttribute("UserId")
    public String getUserId() {
        return this.userId;
    }

}
