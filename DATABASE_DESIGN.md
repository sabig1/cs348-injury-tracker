# Database Design — Sports Injury Tracker

**Course:** CS348  
**Application:** Sports Injury Tracker  
**DBMS:** MySQL 8.4

## Overview

This database stores athlete injuries for a school / club sports program. Medical staff can record who got hurt, what the injury was, how severe it was, how long the athlete was out, and which treatments were used.

There are **8 tables**. The main table is `injuries`. The supporting many-to-many table is `injury_treatments`. The other tables are lookup / reference data used by the UI and by foreign keys.

## Entity relationship (text)

```
sports 1──* teams 1──* athletes 1──* injuries *──1 body_parts
                                          *──1 injury_types
                                          1──* injury_treatments *──1 treatments
```

- One sport has many teams  
- One team has many athletes  
- One athlete can have many injuries  
- One injury involves one body part and one injury type  
- One injury can have many treatments, and one treatment can be used on many injuries (`injury_treatments`)

## Tables

### 1. `sports`

| Column | Type | Notes |
| --- | --- | --- |
| `sport_id` | INT | **Primary key**, auto-increment |
| `name` | VARCHAR(60) | Unique |
| `season` | VARCHAR(20) | e.g. Fall, Winter, Spring |

### 2. `teams`

| Column | Type | Notes |
| --- | --- | --- |
| `team_id` | INT | **Primary key**, auto-increment |
| `name` | VARCHAR(80) | |
| `sport_id` | INT | **Foreign key** → `sports.sport_id` |
| `division` | VARCHAR(40) | e.g. Division I |

Unique: (`name`, `sport_id`)

### 3. `athletes`

| Column | Type | Notes |
| --- | --- | --- |
| `athlete_id` | INT | **Primary key**, auto-increment |
| `first_name` | VARCHAR(50) | |
| `last_name` | VARCHAR(50) | |
| `date_of_birth` | DATE | |
| `position` | VARCHAR(40) | e.g. Quarterback, Striker |
| `team_id` | INT | **Foreign key** → `teams.team_id` |

### 4. `body_parts`

| Column | Type | Notes |
| --- | --- | --- |
| `body_part_id` | INT | **Primary key**, auto-increment |
| `name` | VARCHAR(50) | Unique (Knee, Ankle, …) |
| `region` | VARCHAR(30) | Lower Body, Upper Body, etc. |

### 5. `injury_types`

| Column | Type | Notes |
| --- | --- | --- |
| `injury_type_id` | INT | **Primary key**, auto-increment |
| `name` | VARCHAR(60) | Unique (Sprain, Fracture, …) |
| `category` | VARCHAR(40) | Ligament, Bone, etc. |

### 6. `treatments`

| Column | Type | Notes |
| --- | --- | --- |
| `treatment_id` | INT | **Primary key**, auto-increment |
| `name` | VARCHAR(60) | Unique (Physiotherapy, Surgery, …) |
| `modality` | VARCHAR(40) | Manual Therapy, Surgical, etc. |

### 7. `injuries` (main table)

| Column | Type | Notes |
| --- | --- | --- |
| `injury_id` | INT | **Primary key**, auto-increment |
| `athlete_id` | INT | **Foreign key** → `athletes.athlete_id` |
| `body_part_id` | INT | **Foreign key** → `body_parts.body_part_id` |
| `injury_type_id` | INT | **Foreign key** → `injury_types.injury_type_id` |
| `date_occurred` | DATE | Required |
| `date_cleared` | DATE | Nullable until the athlete returns |
| `severity` | TINYINT | 1–5 |
| `mechanism` | VARCHAR(20) | Contact / Non-contact / Overuse |
| `status` | VARCHAR(20) | Active / Recovering / Cleared |
| `games_missed` | INT | Default 0 |
| `notes` | VARCHAR(500) | Optional |

**Checks:**
- `severity` between 1 and 5  
- `mechanism` in (`Contact`, `Non-contact`, `Overuse`)  
- `status` in (`Active`, `Recovering`, `Cleared`)  
- `date_cleared` is null or `date_cleared >= date_occurred`

**Indexes:** `date_occurred`, `athlete_id`

### 8. `injury_treatments` (supporting many-to-many)

| Column | Type | Notes |
| --- | --- | --- |
| `injury_id` | INT | **PK** (part 1), **FK** → `injuries.injury_id` **ON DELETE CASCADE** |
| `treatment_id` | INT | **PK** (part 2), **FK** → `treatments.treatment_id` |
| `sessions` | INT | How many sessions of that treatment, default 1 |

Primary key: (`injury_id`, `treatment_id`)

## Primary keys and foreign keys summary

| Table | Primary key | Foreign keys |
| --- | --- | --- |
| `sports` | `sport_id` | — |
| `teams` | `team_id` | `sport_id` → `sports` |
| `athletes` | `athlete_id` | `team_id` → `teams` |
| `body_parts` | `body_part_id` | — |
| `injury_types` | `injury_type_id` | — |
| `treatments` | `treatment_id` | — |
| `injuries` | `injury_id` | `athlete_id`, `body_part_id`, `injury_type_id` |
| `injury_treatments` | (`injury_id`, `treatment_id`) | `injury_id` (cascade delete), `treatment_id` |

## Design notes

1. **Main feature table:** `injuries`. The CRUD page inserts, updates, and deletes rows here.
2. **Supporting table:** `injury_treatments`. When an injury is saved, its treatment checkboxes rewrite rows in this table. Deleting an injury cascades to these rows.
3. **Lookup tables:** sports, teams, athletes, body parts, injury types, and treatments fill the dropdowns and checkboxes in the UI. They are not hard-coded in the front end.
4. **Why mechanism/status are columns, not tables:** they are small fixed sets enforced with CHECK constraints. Still, the UI reads the current values from the database with `SELECT DISTINCT` so the lists stay dynamic.
5. **Full DDL:** `backend/src/main/resources/db/schema.sql`

## Sample seed data (approximate)

| Table | Rows |
| --- | --- |
| sports | 5 |
| teams | 8 |
| athletes | 24 |
| body_parts | 12 |
| injury_types | 8 |
| treatments | 9 |
| injuries | 45 |
| injury_treatments | 101 |
