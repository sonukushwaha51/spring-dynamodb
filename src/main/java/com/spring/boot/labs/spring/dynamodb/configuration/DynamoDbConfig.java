package com.spring.boot.labs.spring.dynamodb.configuration;

import com.spring.boot.labs.spring.dynamodb.model.NotificationEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.sts.StsClient;

import java.net.URI;
import java.util.Arrays;

@Configuration
public class DynamoDbConfig {

    @Value("${dynamodb.region}")
    String region;

    @Value("${dynamodb.endpointUrl}")
    String endPointUrl;

    @Value("${dynamodb.table-name}")
    String tableName;

    @Value("${dynamodb.arnRole}")
    String arnRole;

    @Value("${dynamodb.endpointUrl}")
    String webIdentityTokenFile;

    String arnSession = "dynamodb-session";

    @Autowired
    Environment environment;

    private DynamoDbClient localDynamoDbClient() {
        return DynamoDbClient.builder()
                .endpointOverride(URI.create(endPointUrl))
                .region(Region.US_EAST_1)
                .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create("dummy", "dummy")))
                .build();
    }

    @Bean
    public DynamoDbClient createDynamoDbClient() {
        if (Arrays.asList(environment.getActiveProfiles()).contains("local")) {
            return localDynamoDbClient();
        }
        return dynamoDbClient();
    }

    private DynamoDbClient dynamoDbClient() {
        return DynamoDbClient.builder()
                .region(Region.of(region))
                .credentialsProvider(credentialsProvider())
                .build();
    }

    @Bean
    public DynamoDbTable<NotificationEntity> createTable(DynamoDbEnhancedClient dynamoDbEnhancedClient) {
        return dynamoDbEnhancedClient
                .table(tableName, TableSchema.fromClass(NotificationEntity.class));
    }

    @Bean
    public DynamoDbEnhancedClient createDynamoDbEnhancedClient(DynamoDbClient dynamoDbClient) {
        return DynamoDbEnhancedClient.builder()
                .dynamoDbClient(dynamoDbClient)
                .build();
    }

    public AwsCredentialsProvider credentialsProvider() {
        StsClient stsClient = StsClient.builder()
                .region(Region.of(region))
                .build();
        RefreshableCredentialsProvider credentialsProvider = new RefreshableCredentialsProvider(arnRole, arnSession, webIdentityTokenFile, stsClient);
        return credentialsProvider;
    }

}
