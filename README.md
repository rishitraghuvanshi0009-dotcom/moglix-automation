# Moglix Automation

Single-class Selenium setup. Write your automation steps directly inside
[MoglixAutomation.java](src/main/java/com/moglix/automation/MoglixAutomation.java).

## Prerequisites

Java 17 and Maven are installed for this user account under
`%USERPROFILE%\dev-tools` (`JAVA_HOME` / `MAVEN_HOME` / `PATH` set at user
scope). Open a new terminal for those to take effect, or run:

```powershell
java -version
mvn -version
```

## Running it

In IntelliJ: open `MoglixAutomation.java` and click the green Run arrow next
to `main`.

From a terminal:

```powershell
mvn compile exec:java
```

This opens Chrome and navigates to `https://www.moglix.com`. Add more
Selenium calls below the `driver.get(...)` line in `main` to automate
further steps (clicking, typing, asserting, etc.).
