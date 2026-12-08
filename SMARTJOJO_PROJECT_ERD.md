# SmartJoJo Project ERD

This ERD is based on both:

- `C:\Users\HP\Downloads\SmartJoJo Database Schema.sql`
- Java JPA entities in `src/java/za/ac/tut/entities`

## Mermaid ERD

```mermaid
erDiagram
    USERS {
        BIGINT id PK
        VARCHAR USER_TYPE
        VARCHAR fullname
        VARCHAR idno UK
        VARCHAR email UK
        VARCHAR cell_no UK
        VARCHAR password
    }

    ADMIN {
        BIGINT id PK, FK
        VARCHAR staff_no UK
    }

    STUDENT {
        BIGINT id PK, FK
        VARCHAR student_no UK
        BOOLEAN is_enrolled
        DATETIME enrolled_date
    }

    TECHNICIAN {
        BIGINT id PK, FK
        INT staff_no UK
    }

    TANK {
        BIGINT id PK
        VARCHAR tank_name
        DOUBLE capacity
        VARCHAR location
        BOOLEAN available
    }

    SENSOR {
        BIGINT id PK
        DATETIME reading_time
        BIGINT tank_id FK
        VARCHAR DTYPE
        DOUBLE distance
        VARCHAR status
        VARCHAR quality
        DOUBLE tds_value
    }

    WATER_LEVEL_SENSOR {
        BIGINT id PK, FK
        DOUBLE distance
        VARCHAR status
    }

    WATER_QUALITY_SENSOR {
        BIGINT id PK, FK
        DOUBLE tds_value
        VARCHAR quality
    }

    ALERT {
        BIGINT id PK
        VARCHAR alert_type
        TEXT message
        DATETIME alertDate
        BIGINT sensor_id FK
    }

    NOTIFICATION {
        BIGINT id PK
        VARCHAR notificationType
        TEXT message
        BIGINT alert_id FK
    }

    USER_NOTIFICATION {
        BIGINT notification_id PK, FK
        BIGINT user_id PK, FK
    }

    MAINTENANCE {
        BIGINT id PK
        VARCHAR fault
        TEXT service
        DATETIME service_date
        DOUBLE invoice
        BIGINT tank_id_fk FK
        BIGINT technician_id_fk FK
    }

    HISTORY {
        BIGINT id PK
        BIGINT tank_id FK
        DOUBLE max_level
        DOUBLE avg_level
        DOUBLE hourly_depletion_rate
        DATETIME calc_date
    }

    PREDICTION {
        BIGINT id PK
        BIGINT tank_id FK
        DOUBLE predicted_level
        DATETIME predicted_for_time
        VARCHAR confidence_level
    }

    USERS ||--o| ADMIN : "is an"
    USERS ||--o| STUDENT : "is a"
    USERS ||--o| TECHNICIAN : "is a"

    TANK ||--o{ SENSOR : "has readings from"
    SENSOR ||--o| WATER_LEVEL_SENSOR : "may be"
    SENSOR ||--o| WATER_QUALITY_SENSOR : "may be"

    SENSOR ||--o{ ALERT : "triggers"
    ALERT ||--o| NOTIFICATION : "creates"

    NOTIFICATION ||--o{ USER_NOTIFICATION : "sent through"
    USERS ||--o{ USER_NOTIFICATION : "receives through"

    TECHNICIAN ||--o{ MAINTENANCE : "performs"
    TANK ||--o{ MAINTENANCE : "has"

    TANK ||--o{ HISTORY : "has calculated"
    TANK ||--o{ PREDICTION : "has predicted"
```

## Relationship Explanation

### User inheritance

`Users` is the parent table for the different user types.

- One `Users` record can have one matching `Admin` record.
- One `Users` record can have one matching `Student` record.
- One `Users` record can have one matching `Technician` record.

The child tables use the same `id` as the parent `users.id`. This is joined-table inheritance.

Example:

- `users.id = 5`
- `technician.id = 5`

That means user 5 is also a technician.

### Tank and sensor readings

One `Tank` can have many `Sensor` records.

Each sensor reading belongs to one tank through:

```text
sensor.tank_id -> tank.id
```

This means the sensor table stores readings over time for each tank.

### Sensor inheritance

`Sensor` is the parent table for:

- `WaterLevelSensor`
- `WaterQualitySensor`

The child tables use the same primary key as `sensor.id`.

Example:

- `sensor.id = 10`
- `waterlevelsensor.id = 10`

That means sensor reading 10 is a water-level reading.

Note: the schema also stores `distance`, `status`, `quality`, and `tds_value` in the parent `sensor` table. The child tables also repeat some of these fields. That is why the ERD shows both the parent-child inheritance and those columns.

### Alerts and notifications

One `Sensor` reading can trigger many `Alert` records:

```text
alert.sensor_id -> sensor.id
```

One `Alert` can have one `Notification`:

```text
notification.alert_id -> alert.id
```

In the Java entity, `Alert` and `Notification` are modeled as a one-to-one relationship.

### Notifications and users

Notifications can be sent to many users, and users can receive many notifications.

That many-to-many relationship is handled by the bridge table:

```text
user_notification
```

It connects:

```text
user_notification.notification_id -> notification.id
user_notification.user_id -> users.id
```

### Maintenance

One `Technician` can perform many maintenance jobs.

One `Tank` can have many maintenance jobs.

Each maintenance record belongs to:

```text
maintenance.technician_id_fk -> technician.id
maintenance.tank_id_fk -> tank.id
```

### History and prediction

One `Tank` can have many `History` records. These are calculated summaries such as max level, average level, and depletion rate.

One `Tank` can also have many `Prediction` records. These store predicted tank levels for future times.

## Main Flow Of The System

```text
Tank
  -> Sensor readings
  -> Alerts
  -> Notifications
  -> Users

Tank
  -> History
  -> Prediction

Technician
  -> Maintenance
  -> Tank
```

The center of the system is the `Tank`. Most operational data connects back to it: readings, alerts, history, predictions, and maintenance.
