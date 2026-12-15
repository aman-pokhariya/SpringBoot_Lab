# DevConnect | Spring Boot Lab 01 | Group B

Developer and Project REST APIs using Spring Boot, Spring Data JPA and PostgreSQL. The package structure and relationships come from the [Group B starter](https://github.com/ayushsharmasst/DevConnectGroupB).

## Run locally

Install a JDK (17 or 21) and PostgreSQL. Create the database once in pgAdmin or psql if it does not exist. The quotes preserve the capital B.

```sql
CREATE DATABASE "devconnectB";
```

In PowerShell, open the folder containing `pom.xml` and run the following. Keep credentials in the terminal environment only.

```powershell
$env:JAVA_HOME = Split-Path -Parent (Split-Path -Parent (Get-Command javac).Source)
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new('', (Read-Host 'PostgreSQL password' -AsSecureString)).Password
.\mvnw.cmd spring-boot:run
```

The defaults are user `postgres` and URL `jdbc:postgresql://localhost:5432/devconnectB`. Override these with `DB_USERNAME` and `DB_URL` if needed. On macOS/Linux export the same database variables and use `./mvnw spring-boot:run`. Hibernate creates or updates the tables on startup. Check [the health endpoint](http://localhost:8080/health).

Run [scripts/skills.sql](scripts/skills.sql) in the **devconnectB** database after startup to add sample skills. It is safe to repeat. Use the IDs printed by the query in your requests.

## Endpoints

Base URL `http://localhost:8080/api/v1`. Send JSON with `Content-Type: application/json`.

| Operation | Developers | Projects |
| --- | --- | --- |
| Create | POST `/developers` | POST `/projects` |
| List | GET `/developers` | GET `/projects` |
| Retrieve | GET `/developers/{id}` | GET `/projects/{id}` |
| Replace | PUT `/developers/{id}` | PUT `/projects/{id}` |
| Edit | PATCH `/developers/{id}` | PATCH `/projects/{id}` |
| Find by skill | GET `/developers/search?skill=Java` | GET `/projects/search?skill=Java` |

**GET `/developers/{developerId}/projects`** (also `/projects/developer/{developerId}`) lists projects the developer owns or has joined. Project skill search uses the skills of the owner and members because the model has no separate project skill list. Both searches match a complete skill name, ignoring case. A record appears at most once.

Responses use 201 for creation, 200 for reads and updates, `[]` for empty results, 400 for invalid input, 404 for a missing record or relationship ID, and 409 for a duplicate email, phone number or profile URL.

## Request and response fields

POST and PUT share the same full request for each resource. PUT replaces all writable fields, clearing omitted options and ID lists. PATCH accepts a subset. Omitted fields and explicit JSON `null` stay unchanged on PATCH. A supplied list replaces the old one, `[]` clears it, and repeated IDs count once. To clear an optional scalar, leave it out of a PUT.

**Developer** example

```json
{
  "name": "Asha Rao",
  "email": "asha@example.org",
  "phoneNumber": "9000000001",
  "bio": "Backend developer",
  "yearsOfExperience": 1.5,
  "skillIds": [1]
}
```

The first five fields are required. Optional fields are `city`, `gitHubUrl`, `linkedInUrl` and `skillIds` (existing skills). The response contains the profile fields plus sorted skill names in `skills`, with `skillIds` in matching order.

**Project** example

```json
{
  "title": "Study planner",
  "description": "Plan study sessions",
  "status": "OPEN",
  "ownerId": 1,
  "memberIds": []
}
```

Use a real developer ID for the owner. The first four fields are required. Status can be `OPEN`, `IN_PROGRESS`, `COMPLETED` or `CANCELLED`. Optional `memberIds` references existing developers. Ownership is separate from membership. Newly added members are contributors. The response contains all five fields.

Both responses include server-managed `id`, `createdAt` and `updatedAt`. List responses are arrays of these same DTOs. Related entities are never serialized recursively.

## Verification

The Maven build and Spring context test passed with Java 21 and PostgreSQL 17. [scripts/verify_api.py](scripts/verify_api.py) is the executable HTTP request checklist (Python 3, standard library). It creates two developers and one project per run, so point the app at a lab database. Supply the actual Java and PostgreSQL skill IDs from the SQL step.

```powershell
py -3 scripts/verify_api.py --java-id 1 --postgres-id 2
```

The checks cover creation, retrieval, lists, PUT, PATCH, DTO fields, skill matches and misses, owner/member lookups, duplicate handling, bad input and unknown IDs. Restart the app against the same database and rerun the script with the printed `--recheck OWNER MEMBER PROJECT` IDs to confirm persistence. The restart check only reads data.

All 40 HTTP requests passed against PostgreSQL. The saved profiles, project edits, owner, membership and skill searches were also verified after an application restart.
