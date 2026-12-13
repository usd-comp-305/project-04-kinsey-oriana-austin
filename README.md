# Log Analyzer / Intrusion Detector

**COMP 305 - Project 4**
Kinsey Runquist · Oriana Castillo · Austin Lorja

A command-line threat detection and response engine written in Java. It reads
an authentication/network log file, detects suspicious behavior (brute force, 
password spraying, port scans, impossible travel), groups related alerts into incidents, and 
triggers simulated responses such as blocking an IP, locking an account, or 
adding an entity to a watchlist. 

## Table of Contents

1. [Prerequisites](#prerequisites)
2. [Getting Started](#getting-started)
3. [Running the Program](#running-the-program)
4. [Log File Format](#log-file-format)
5. [Example Output](#example-output)
6. [Sample Logs](#sample-logs)
7. [How It Works](#how-it-works)
8. [Design](#design)
9. [Testing and Code Quality](#testing-and-code-quality)
10. [Project Structure](#project-structure)
11. [Assumptions and Limitations](#assumptions-and-limitations)
12. [Troubleshooting](#troubleshooting)
13. [Contributors](#contributors)

## Prerequisites

| Tool | Version | Notes |
|---|---|---|
| **Java JDK** | **23** | Required. Our CI uses Temurin 23. Newer versions (24+) may not work with our Gradle version; see [Troubleshooting](#troubleshooting). |
| **Git** | any | To clone the repository |
| **Gradle** | *not needed* | The project includes the Gradle Wrapper (`./gradlew`), which downloads Gradle 8.10.2 automatically the first time you run it |

Check Java version:

```bash
java -version
```

Should see something like `openjdk version" 23..."`. If you don't have
Java 23, download it from [Adoptium (Temurin)](https://adoptium.net/temurin/releases/?version=23).

> An internet connection is needed the first time you build, so Gradle can 
> download itself and the project's dependencies. 

## Getting Started

**1. Clone the Repository**

```bash
git clone https://github.com/usd-comp-305/project-04-kinsey-oriana-austin.git
cd project-04-kinsey-oriana-austin
```

**2. Build the project**

macOS / Linux:

```bash
./gradlew build
```

Windows (Command Prompt or PowerShell):

```bash
gradlew.bat build
```

This compiles the code, runs all tests, and runs Checkstyle and SpotBugs. You should see:

```
BUILD SUCCESSFUL
```

## Running the Program

Give the program **one** argument: the path to a log file. 

```bash
./gradlew run --args="samples/password-spray.log"
```

(On Windows use `gradlew.bat run --args="samples/password-spray.log"`.)

| What you type | What happens |
|---|---|
| `./gradlew run --args="samples/password-spray.log"` | Prints the report |
| `./gradlew run` (no file) | `Usage: ./gradlew run --args="<log file>"` |
| `./gradlew run --args="missing.log"` | `Could not read missing.log` |

Paths are relative to the project's top folder.

## Log File Format 

Each line is **5 fields separated by spaces**:

```
<timestamp> <ip> <username> <event type> <port>
```

| Field | Example | Notes |
|---|---|---|
| timestamp | `2026-12-01T10:00:00Z` | ISO-8601, UTC |
| ip | `10.0.0.5` | IPv4 address |
| username | `alice` | Use `-` if there is no username |
| event type | `LOGIN_FAILURE` | `LOGIN_FAILURE`, `LOGIN_SUCCESS`, or `CONNECTION_ATTEMPT` |
| port | `22`| Use `-` if there is no port |

Example: 

```
2026-12-01T10:00:00Z 10.0.0.7 alice LOGIN_FAILURE 22
```

Lines that don't match this format are **skipped** without crashing

---

## Example Output

```bash
./gradlew run --args="samples/password-spray.log"
```

```
ALERTS
  [HIGH] BruteForce (source IP) on 10.0.0.7
  [HIGH] PasswordSpray on 10.0.0.7

INCIDENTS
  INC-001 10.0.0.7 HIGH Contained

ACTIONS 
  Block IP 10.0.0.7

```

**How to read it:**

- **ALERTS** - every alert a detection rule raised: `[severity] rule on entity`
- **INCIDENTS** - open cases (not yet Resolved): 'ID entity severity state'
- **ACTIONS** - every response take, including undos

Here, one IP tried 5 different usernames. Two rules fired, but the alerts were
grouped into **one** incident and the IP was blocked **once**.

---
## Sample Logs

The `samples/` folder has ready-made logs that each show a different behavior:

| File | What it shows | Expected result |
|---|---|---|
| `brute-force.log` | 5 failed logins from one IP | Block IP |
| `password-spray.log` | One IP tries 5 different usernames | 2 alerts -> 1 incident -> 1 block |
| `port-scan.log` | One IP connects to 10 different ports | MEDIUM -> Watch IP |
| `clean.log` | Normal logins (one typo) | `none` in every section |
| `reopen.log` | Attack -> block expires -> attacker returns | Block -> Undo -> Block (same INC-001) |
|`all-attacks.log` | Every attack type plus a junk line | Multiple blocks and a lock |
| `impossible-travel.log` | Same user logs in from San Diego, then Moscow 10 min later | Lock account |

**Reopen examples:**

```bash
./gradlew run --args="samples/reopen.log"
```

```
ALERTS
  [HIGH] BruteForce (source IP) on 10.0.0.5
  [HIGH] BruteForce (source IP) on 10.0.0.5
 
INCIDENTS
  INC-001 10.0.0.5 HIGH Contained
 
ACTIONS
  Block IP 10.0.0.5
  Undo Block IP 10.0.0.5
  Block IP 10.0.0.5
 
```
 
---

## How It Works

```
log file
   │
   ▼
AuthLogParser  turns each line into a LogEntry (skips bad lines)
   │
   ▼
DetectionEngine
   ├─ KnownBadIpEnricher   tags entries from known-bad IPs
   └─ Detection rules      BruteForce (IP + username), PasswordSpray, PortScan, ImpossibleTravel
   │
   ▼  alerts
CorrelationEngine  (groups alerts by entity into incidents)
   │
   ▼  notifies (Observer)
ResponseManager  (watches / blocks / locks, then undoes after expiry)
   │
   ▼
Report                 ALERTS · INCIDENTS · ACTIONS
```

`Analyzer` is the main class. It creates every component, connects them, sends
the log through **one line at a time**, and prints the report. 

### Detection Rules

| Rule | Detects | Default trigger | Severity |
|---|---|---|---|
| BruteForce (source IP) | Many failed logins from one IP | 5 failures in 60 s | HIGH |
| BruteForce (username) | Many failed logins on one account | 5 failures in 60 s | HIGH |
| PasswordSpray | One IP failing on many accounts | 5 different usernames in 5 min | HIGH |
| PortScan | One IP probing many ports | 10 different ports in 60 sec | MEDIUM |
| ImpossibleTravel | Same user logging in from two locations too fast | 2 successful logins, different locations, within 1 hour | HIGH |

If the IP is on the **known-bad list**, the severity is raised one level
(e.g. HIGH -> CRITICAL, MEDIUM -> HIGH).

Locations come from a small in-memory table (`InMemoryLocationLookup`).

### Incident lifecycle

```
New → Investigating → Contained → Resolved
          ▲                           │
          └─────── reopen ────────────┘
```

| State | Meaning | Moved here by |
|---|---|---|
| New | Incident just created | CorrelationEngine |
| Investigating | Ready for a response (the only state that allows one) | CorrelationEngine |
| Contained | A response is in place | ResponseManager |
| Resolved | Response expired and was undone | ResponseManager |

If a Resolved incident gets a new alert, it **reopens** (same ID, same alerts).

### Responses

| Incident | Action |
|---|---|
| LOW / MEDIUM | **Watch** – add to the watchlist |
| HIGH / CRITICAL on an IP | **Block IP** |
| HIGH / CRITICAL on a username | **Lock account** |

Responses expire **30 minutes after the incident's last alert**. The action is
undone and the incident becomes Resolved. Time is based on the **log
timestamps**, not the system clock.
 
---

## Design

### Design patterns

| Pattern | Where | Why |
|---|---|---|
| **Strategy** | `DetectionRule` (every rule) | The engine runs any rule the same way; new rules can be added without changing it |
| **Template Method** | `WindowedRule` | Shared sliding-window logic; each rule only fills in what to count |
| **Observer** | `IncidentListener` / `CorrelationEngine` → `ResponseManager` | ResponseManager is notified whenever an incident changes |
| **State** | `IncidentState` (`NewState`, `InvestigatingState`, `ContainedState`, `ResolvedState`) | Each state decides what comes next and whether a response is allowed |
| **Command** | `ResponseAction` (`BlockIPAction`, `LockAccountAction`, `WatchlistAction`) | Each action can `execute()`, `undo()`, and `describe()` itself |

### OOP and SOLID

- **Abstraction:** parsers, rules, enrichers, listeners, and actions are interfaces.
- **Encapsulation:** `LogEntry` and `Alert` are immutable; lists are returned as copies.
- **Inheritance:** concrete rules extend `WindowedRule`.
- **Polymorphism:** the engine treats every `DetectionRule` and `ResponseAction` the same.
- **Single Responsibility:** parsing, detecting, correlating, and responding are separate classes.
- **Open/Closed:** add a rule or action without changing existing code.
- **Dependency Inversion:** components depend on interfaces and are passed in (injected).

---

## Testing and Code Quality

The project was built with **test-driven development** (failing test → code →
commit) using JUnit 5 and Mockito.

| Command | What it does |
|---|---|
| `./gradlew test` | Runs all tests |
| `./gradlew build` | Compiles, tests, and runs Checkstyle + SpotBugs |

Reports are generated in `build/reports/`:

| Report | Location |
|---|---|
| Test results | `build/reports/tests/test/index.html` |
| Code coverage (JaCoCo) | `build/reports/jacoco/test/html/index.html` |
| Checkstyle | `build/reports/checkstyle/main.html` |

**GitHub Actions** runs `./gradlew build` on every push and pull request.
 
---

## Project Structure

```
project-04-kinsey-oriana-austin/
├── build.gradle              build config (main class, Checkstyle, SpotBugs, JaCoCo)
├── config/checkstyle/        Checkstyle rules
├── samples/                  demo log files
└── src/
    ├── main/java/edu/sandiego/comp305/
    │   ├── Analyzer.java             main program
    │   ├── (parsing)                 LogParser, AuthLogParser, LogEntry, EventType
    │   ├── (detection)               DetectionEngine, DetectionRule, WindowedRule,
    │   │                             BruteForceRule, PasswordSprayRule, PortScanRule,
    │   │                             ImpossibleTravelRule, Enricher, KnownBadIpEnricher,
    │   │                             ProfileStore, EntityProfile, LocationLookup,
    │   │                             InMemoryLocationLookup
    │   ├── (correlation)             CorrelationEngine, Alert, AlertListener, Severity,
    │   │                             Incident, IncidentListener, IncidentState + 4 states
    │   └── (response)                ResponseManager, ResponseAction, BlockIPAction,
    │                                 LockAccountAction, WatchlistAction,
    │                                 BlockList, LockedAccounts, Watchlist
    └── test/
        ├── java/edu/sandiego/comp305/   unit and integration tests
        └── resources/auth.log           log file used by AnalyzerTest
```

---

## Assumptions and Limitations

- **Log timestamps drive time**, not the system clock.
- **One log format** is supported.
- **Input is roughly in time order**; out-of-order entries are not handled.
- **Responses are simulated**: no real firewall or account system is changed.
- **State is in memory only** and is lost when the program ends.
- The **known-bad IP list is hardcoded** in `Analyzer` (`203.0.113.66`).
- **Locations are simulated** with a small hardcoded table in `Analyzer`.
- The INCIDENTS section only lists **open** incidents. If every response has
  expired by the end of the log, it shows `none` (the undos still appear
  under ACTIONS).

---

## Troubleshooting

**`Unsupported class file major version 67` (or 68, 69…)**
Your Java version doesn't match what Gradle supports. Major version 67 = Java 23.
Install **Java 23** and make sure `java -version` shows it. In IntelliJ, also
check **Settings → Build Tools → Gradle → Gradle JVM** is set to 23.

**`permission denied: ./gradlew`** (macOS / Linux)
Make the wrapper executable:

```bash
chmod +x gradlew
```

**`JAVA_HOME is not set` or `java: command not found`**
Java isn't installed or isn't on your PATH. Install Java 23 and restart your
terminal.

**`Could not read <file>`**
The path is wrong. Paths are relative to the project's top folder, e.g.
`samples/brute-force.log`, not `brute-force.log`.

**`Usage: ./gradlew run --args="<log file>"`**
You didn't pass a file. Put the path inside `--args="..."`, with the quotes.

**Build fails with Checkstyle errors**
Open `build/reports/checkstyle/main.html` to see the exact line. Common ones:
line longer than 80 characters, file missing a newline at the end, or a missing
blank line before a method.

**First build is slow or fails to download**
The first build downloads Gradle and dependencies, so you need an internet
connection. Later builds are much faster.
 
---

## Contributors

| Name | Area |
|---|---|
| **Kinsey Runquist** | Detection: `LogEntry`, `AuthLogParser`, `KnownBadIpEnricher`, `WindowedRule`, `BruteForceRule`, `PasswordSprayRule`, `PortScanRule`, `ImpossibleTravelRule`, `DetectionEngine` |
| **Austin Lorja** | Correlation and incidents: `Alert`, `Severity`, `ProfileStore`, `EntityProfile`, `Incident`, incident states, `CorrelationEngine`; JaCoCo setup |
| **Oriana Castillo** | Response and main program: `ResponseAction`, `BlockIPAction`, `LockAccountAction`, `WatchlistAction`, `BlockList`, `LockedAccounts`, `Watchlist`, `ResponseManager`, `Analyzer`, `InMemoryLocationLookup`, sample logs, README |
