# CS348 Sports Injury Tracker: AI Usage Documentation

## AI tools used

I used two AI tools on this project: Cursor as my IDE, and Claude (Anthropic) as an assistant. I reviewed, tested and adjusted everything they produced before it went into the project.

| Tool | What it is | How I used it |
| --- | --- | --- |
| Cursor | AI-assisted code editor (my main IDE) | Writing and improving Angular frontend and Spring Boot backend code, inline suggestions, explaining code |
| Claude (Anthropic) | AI assistant | Explaining concepts, Google Cloud deployment steps, transaction isolation and index changes, demo preparation |

## Tasks AI assisted with

AI mainly helped me learn Angular and improve code I had already written; the database design and features are my own.

**Frontend (Angular)**

- Explaining Angular concepts I was new to: components, services, routing, and binding form inputs to data.
- Showing how to add and use icons in the UI.
- Suggesting cleaner ways to structure the injury form, the injury list, and the report page.

**Backend (Spring Boot)**

- Suggesting improvements to my controller and DAO code, such as cleaner JdbcTemplate queries and error handling.
- Explaining prepared statements and why parameterized queries prevent SQL injection.
- Helping me add transaction isolation levels to the create, update, delete and report methods, with the reasoning for each choice.

**Database (MySQL)**

- Explaining how indexes speed up the filtered queries behind the report, and helping me add the `idx_injuries_status_date` index.
- Explaining isolation levels (READ COMMITTED vs REPEATABLE READ) and how they affect concurrent users.

**Deployment and demo**

- Step-by-step help deploying the app to Google Cloud (Cloud Run and Cloud SQL), including fixing a CORS error on the live site.
- Help preparing the demo recording and a script to keep my explanation organized.

## How I verified and modified the output

I never pasted AI output in blindly: every suggestion was read, run and tested against my own database before I kept it.

- **Ran and tested everything.** After each change I ran the Angular app and Spring Boot backend locally and checked that adding, editing and deleting injuries worked and the report updated.
- **Checked SQL in MySQL Workbench.** I ran the queries myself and used `EXPLAIN` to confirm the report queries actually use the new index.
- **Tested SQL injection myself.** I entered `'); DROP TABLE injuries; --` in the notes field and confirmed it was saved as plain text and the table was not affected.
- **Rewrote what didn't fit.** I changed suggested code to match my schema, table and column names, and existing code style, and dropped suggestions that added things my project didn't need.
- **Made sure I understood it.** When AI explained a concept (isolation levels, indexes, Angular routing), I compared it against the course material and only used what I could explain myself.
- **Tested the live cloud site.** After deploying, I added, edited and deleted records on the public URL to confirm it works end to end.
