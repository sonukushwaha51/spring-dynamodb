package com.spring.boot.labs.spring.dynamodb.configuration;

import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.AwsSessionCredentials;
import software.amazon.awssdk.services.sts.StsClient;
import software.amazon.awssdk.services.sts.model.AssumeRoleWithWebIdentityRequest;
import software.amazon.awssdk.services.sts.model.AssumeRoleWithWebIdentityResponse;

import java.time.Instant;

public class RefreshableCredentialsProvider implements AwsCredentialsProvider {

    private final String arnRole;

    private final String arnSession;

    private final String webIdentityTokenFile;

    AwsSessionCredentials sessionCredentials;

    private final StsClient stsClient;

    private Instant expiration;

    public RefreshableCredentialsProvider(String arnRole, String arnSession, String webIdentityTokenFile, StsClient stsClient) {
        this.arnRole = arnRole;
        this.arnSession = arnSession;
        this.webIdentityTokenFile = webIdentityTokenFile;
        this.stsClient = stsClient;
        resolveCredentials();
    }

    @Override
    public AwsCredentials resolveCredentials() {
        if (sessionCredentials == null || isTokenExpired()) {
            refreshCredentials();
        }
        return sessionCredentials;
    }

    private void refreshCredentials() {
        AssumeRoleWithWebIdentityRequest request = AssumeRoleWithWebIdentityRequest.builder()
                .webIdentityToken(webIdentityTokenFile)
                .roleArn(arnRole)
                .roleSessionName(arnSession)
                .build();
        AssumeRoleWithWebIdentityResponse response = stsClient.assumeRoleWithWebIdentity(request);
        sessionCredentials = AwsSessionCredentials.create(response.credentials().accessKeyId(),
                response.credentials().secretAccessKey(), response.credentials().sessionToken());
        expiration = response.credentials().expiration();
    }

    private boolean isTokenExpired() {
        return expiration.isBefore(Instant.now());
    }

}
