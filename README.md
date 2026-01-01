# spring-dynamodb
Dynamo Db implementation in spring boot

`cd src/test/resources/docker/`

`docker compose -f docker-compose.yml up -d`

`mvn spring-boot:run`

# AWS CLI Commands for DynamoDB - notifications Table

This document contains AWS CLI commands to create and manipulate a DynamoDB table named `notifications` corresponding to your `NotificationEntity` class.

---

## 1. Create Table

```bash
aws dynamodb create-table \
    --table-name notifications \
    --attribute-definitions \
        AttributeName=userId,AttributeType=S \
        AttributeName=createdDate,AttributeType=S \
    --key-schema \
        AttributeName=userId,KeyType=HASH \
        AttributeName=createdDate,KeyType=RANGE \
    --billing-mode PAY_PER_REQUEST \
    --endpoint-url http://localhost:8000
```

### Explanation:

* `AttributeType=S` → String
* `AttributeType=N` → Number
* `AttributeType=B` → Binary
* `AttributeType=M` → Map
* `AttributeType=L` → List
* `AttributeType=SS` → String Set
* `AttributeType=NS` → Number set
* `AttributeType=BS` → Binary Set

`KeyType`:

* `HASH` → Partition key
* `RANGE` → Sort key

`--billing-mode PAY_PER_REQUEST` → On-demand capacity (no need to specify read/write units)

`--endpoint-url http://localhost:8000` → for local DynamoDB; remove this for AWS cloud.

---

## 2. Put Item

```bash
aws dynamodb put-item \
    --table-name notifications \
    --item '{
        "userId": {"S": "user1"},
        "createdDate": {"S": "2025-12-31T23:59:00Z"},
        "notificationId": {"S": "notif-123"},
        "eventId": {"S": "event-456"},
        "timestamp": {"N": "1735688340000"},
        "items": {"L": [{"M": {"skuId": {"S": "item1"}, "price": {"N": "2"}}}]}
    }' \
    --endpoint-url http://localhost:8000
```

Notes:

* `L` → List
* `M` → Map
* `S` → String
* `N` → Number

---

## 3. Get Item

```bash
aws dynamodb get-item \
    --table-name notifications \
    --key '{
        "userId": {"S": "user1"},
        "createdDate": {"S": "2025-12-31T23:59:00Z"}
    }' \
    --endpoint-url http://localhost:8000
```

---

## 4. Query Items

Query all notifications for a user:

```bash
aws dynamodb query \
    --table-name notifications \
    --key-condition-expression "userId = :uid" \
    --expression-attribute-values '{":uid":{"S":"user1"}}' \
    --endpoint-url http://localhost:8000
```

Query a range of dates:

```bash
aws dynamodb query \
    --table-name notifications \
    --key-condition-expression "userId = :uid AND createdDate BETWEEN :start AND :end" \
    --expression-attribute-values '{
        ":uid":{"S":"user1"},
        ":start":{"S":"2025-12-31T00:00:00Z"},
        ":end":{"S":"2025-12-31T23:59:59Z"}
    }' \
    --endpoint-url http://localhost:8000
```

---

## 5. Delete Item

```bash
aws dynamodb delete-item \
    --table-name notifications \
    --key '{
        "userId": {"S": "user1"},
        "createdDate": {"S": "2025-12-31T23:59:00Z"}
    }' \
    --endpoint-url http://localhost:8000
```

## 6. Describe table

```bash
# Local DynamoDB
aws dynamodb describe-table \
    --table-name notifications \
    --endpoint-url http://localhost:8000

# AWS Cloud
aws dynamodb describe-table \
    --table-name notifications

```

---

### Notes

* For AWS cloud, **remove `--endpoint-url`**.
* Make sure IAM role has appropriate permissions: `dynamodb:CreateTable`, `dynamodb:PutItem`, `dynamodb:GetItem`, `dynamodb:Query`, `dynamodb:DeleteItem`.
* Use ISO 8601 format for `Instant` (`createdDate`) consistently.
* `items` attribute is stored as a List of M

### ARN (Amazon Resource Name)
`arnRole: arn:aws:dynamodb:us-east-1:7656474:table/notifications`

| Part                  | Value      | Meaning                                                                             |
| --------------------- | ---------- | ----------------------------------------------------------------------------------- |
| `arn`                 | literal    | Indicates it’s an Amazon Resource Name                                              |
| `aws`                 | literal    | Partition — usually `aws`; could be `aws-cn` for China or `aws-us-gov` for GovCloud |
| `dynamodb`            | service    | The AWS service — DynamoDB here                                                     |
| `us-east-1`           | region     | AWS region where the resource resides                                               |
| `7656474`             | account-id | Your AWS account number                                |
| `table/notifications` | resource   | The actual resource type and name — here, the table `notifications`                 |

