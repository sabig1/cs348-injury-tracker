# Sports Injury Tracker

CS348 project. Keeps track of athlete injuries for a team's medical staff: who got hurt,
what and where, how long they were out, and which treatments they had.

Angular front end, Spring Boot REST API, MySQL. All the SQL is written by hand and run
through `JdbcTemplate` instead of using an ORM.

## Setup

Needs MySQL running with a `cs348` schema.

Load the tables and sample data (also how to reset the data):

```powershell
# set MYSQL_PWD to your local MySQL root password first
cd backend\src\main\resources\db
Get-Content schema.sql -Raw | mysql -u root -h 127.0.0.1 --protocol=TCP cs348
Get-Content data.sql -Raw | mysql -u root -h 127.0.0.1 --protocol=TCP cs348
```

Start the API on port 8080:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Start the UI on port 4200, in another terminal:

```powershell
cd frontend
npm start
```

Open <http://localhost:4200>. `ng serve` proxies `/api` through to port 8080, so there is
no CORS to deal with in development.

For local DB credentials, copy
`backend/src/main/resources/application-local.properties.example` to
`application-local.properties` and put your MySQL password there. That file is
gitignored. You can also set `DB_USER` / `DB_PASSWORD` environment variables instead.

## Tables

`injuries` is the main table. `injury_treatments` links an injury to the treatments it
received, so one injury can have several and one treatment is used by many injuries. The
rest are lookup tables for the drop-downs. The DDL is in
[schema.sql](backend/src/main/resources/db/schema.sql).

| Table | Primary key | Foreign keys |
| --- | --- | --- |
| `sports` | `sport_id` | |
| `teams` | `team_id` | `sport_id` |
| `athletes` | `athlete_id` | `team_id` |
| `body_parts` | `body_part_id` | |
| `injury_types` | `injury_type_id` | |
| `treatments` | `treatment_id` | |
| `injuries` | `injury_id` | `athlete_id`, `body_part_id`, `injury_type_id` |
| `injury_treatments` | `injury_id` + `treatment_id` | `injury_id`, `treatment_id` |

Severity has to be 1-5, a clearance date cannot be before the date of injury, and deleting
an injury cascades to its rows in `injury_treatments`.

## Code

- Injuries page: `frontend/src/app/injuries/` → `InjuryController` → `InjuryDao`.
  Saving writes both the injury row and its treatment rows, so `create` and `update` are
  `@Transactional`. An update deletes the old treatment rows and inserts the new set.
- Report page: `frontend/src/app/report/` → `ReportController` → `ReportDao`.
  `buildWhere` builds the `WHERE` clause out of whichever filters were filled in and binds
  the values as `?` parameters. The same clause is used for the rows, the totals and the
  group-by table.
- The drop-downs and treatment check-boxes come from `LookupDao` via `/api/lookups`.
