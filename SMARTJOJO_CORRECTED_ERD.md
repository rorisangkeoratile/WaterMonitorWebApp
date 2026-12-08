# SmartJojo Corrected ERD

```mermaid
erDiagram
    USERS {
        BIGINT id PK
        VARCHAR user_type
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
        BIGINT tank_id FK
        VARCHAR DTYPE
        DATETIME reading_time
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
        VARCHAR quality
        DOUBLE tds_value
    }

    ALERT {
        BIGINT id PK
        BIGINT sensor_id FK
        VARCHAR alert_type
        VARCHAR message
        DATETIME alertDate
    }

    NOTIFICATION {
        BIGINT id PK
        BIGINT alert_id FK
        VARCHAR notificationType
        VARCHAR message
    }

    USER_NOTIFICATION {
        BIGINT notification_id PK, FK
        BIGINT user_id PK, FK
    }

    MAINTENANCE {
        BIGINT id PK
        BIGINT technician_id_fk FK
        BIGINT tank_id_fk FK
        VARCHAR fault
        VARCHAR service
        DATETIME service_date
        DOUBLE invoice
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

    USERS ||--|| ADMIN : "is a"
    USERS ||--|| STUDENT : "is a"
    USERS ||--|| TECHNICIAN : "is a"

    TANK ||--o{ SENSOR : "has readings"
    SENSOR ||--o| WATER_LEVEL_SENSOR : "level details"
    SENSOR ||--o| WATER_QUALITY_SENSOR : "quality details"

    SENSOR ||--o{ ALERT : "triggers"
    ALERT ||--o| NOTIFICATION : "generates"

    USERS ||--o{ USER_NOTIFICATION : "receives"
    NOTIFICATION ||--o{ USER_NOTIFICATION : "delivered to"

    TECHNICIAN ||--o{ MAINTENANCE : "performs"
    TANK ||--o{ MAINTENANCE : "has"

    TANK ||--o{ HISTORY : "has analytics history"
    TANK ||--o{ PREDICTION : "has predictions"
```

## Simpler Sensor Version

Your Arduino sends one combined sensor reading with water level and quality values together. If your lecturer allows a simpler ERD, this version is easier to explain because it removes the split child sensor tables.

```mermaid
erDiagram
    USERS {
        BIGINT id PK
        VARCHAR user_type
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

    SENSOR_READING {
        BIGINT id PK
        BIGINT tank_id FK
        DATETIME reading_time
        DOUBLE distance
        VARCHAR status
        VARCHAR quality
        DOUBLE tds_value
    }

    ALERT {
        BIGINT id PK
        BIGINT sensor_id FK
        VARCHAR alert_type
        VARCHAR message
        DATETIME alertDate
    }

    NOTIFICATION {
        BIGINT id PK
        BIGINT alert_id FK
        VARCHAR notificationType
        VARCHAR message
    }

    USER_NOTIFICATION {
        BIGINT notification_id PK, FK
        BIGINT user_id PK, FK
    }

    MAINTENANCE {
        BIGINT id PK
        BIGINT technician_id_fk FK
        BIGINT tank_id_fk FK
        VARCHAR fault
        VARCHAR service
        DATETIME service_date
        DOUBLE invoice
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

    USERS ||--|| ADMIN : "is a"
    USERS ||--|| STUDENT : "is a"
    USERS ||--|| TECHNICIAN : "is a"

    TANK ||--o{ SENSOR_READING : "has"
    SENSOR_READING ||--o{ ALERT : "triggers"
    ALERT ||--o| NOTIFICATION : "generates"

    USERS ||--o{ USER_NOTIFICATION : "receives"
    NOTIFICATION ||--o{ USER_NOTIFICATION : "delivered to"

    TECHNICIAN ||--o{ MAINTENANCE : "performs"
    TANK ||--o{ MAINTENANCE : "has"

    TANK ||--o{ HISTORY : "has analytics history"
    TANK ||--o{ PREDICTION : "has predictions"
```
