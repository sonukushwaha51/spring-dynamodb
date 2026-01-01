package com.spring.boot.labs.spring.dynamodb.model;

import lombok.Data;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;

@Data
@DynamoDbBean
public class Item {

    private String skuId;

    private Double price;
}
