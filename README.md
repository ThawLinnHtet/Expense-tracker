# BudgetMate

 A lightweight personal budgeting desktop application written in Java.

**Project layout (important paths)**
- `src/main/java` — Java source code
- `src/main/resources` — resource files, including `sql/` for DB setup
- `client_secret.json` — Google OAuth credential (DO NOT commit to public repos)
- `pom.xml` — Maven build file
- `target/` — Maven build output (ignored)

**Quick Summary**
- Language: Java
- Build: Maven
- Target JDK: Java 21 (LTS)

**Features**
- Track income and expenses
- Monthly budgets and goals
- Google OAuth login integration (requires `client_secret.json`)
- Send emails via configured SMTP

**Prerequisites**
- Java 21 JDK installed and available on `PATH` or via `JAVA_HOME`.
- Maven 3.6+ (recommended 3.8+).
- MySQL (or compatible) if you want to use the provided SQL files to initialize a database.

Setup guide
-----------

1. Install Java 21 and set `JAVA_HOME` (PowerShell example):

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21'
$env:PATH = "$env:JAVA_HOME\bin;" + $env:PATH
java -version
mvn -v
```

2. Database setup (optional):
- SQL scripts are under `src/main/resources/sql` — run the files there to create tables and seed data (e.g. `users.sql`, `transactions.sql`).

3. Add Google OAuth credentials:
- Place your `client_secret.json` at the project root (`budgetmate/client_secret.json`) or the location expected by the app. **Do not** commit this file to a public repository.

Build & run
-----------

Compile and package (skip tests first to ensure compilation):
```powershell
mvn -DskipTests clean package
```

Run the packaged fat JAR (created by Maven Shade plugin):
```powershell
java -jar target/budgetmate-with-dependencies.jar
```

Or run directly with Maven (exec plugin):
```powershell
mvn exec:java -Dexec.mainClass="com.budgetmate.ui.Login"
```

Tests
-----

Run all unit tests:
```powershell
mvn test
```

Troubleshooting & Notes
-----------------------
- If the build fails with Java version errors, confirm Maven is seeing JDK 21 (`mvn -v`).
- Some third-party libraries may require updates for Java 21 compatibility; if you get errors, share the build output and I can suggest fixes.
- `client_secret.json` contains sensitive credentials — if accidentally committed, revoke/regenerate credentials in Google Cloud Console.

Git & GitHub
------------
- Recommended `.gitignore` entries: `target/`, `client_secret.json`, `.idea/`, `.vscode/`, `*.iml`, `*.class`, `node_modules/` (if present).

Contributing
------------
- Fork the repository, create a feature branch, and open a pull request. Include tests for functionality you add.

License
-------
This project does not include a license file by default. Add a `LICENSE` (for example MIT) if you want to make the project open-source.

Contact
-------
- For help or to report issues, open a GitHub issue in the repository once it's created.
