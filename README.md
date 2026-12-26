# Playwright Smart-Healing & Triage Framework

Playwright Java + TestNG framework implementing ranked fallback self-healing locators and structured JSON failure/healing diagnostics for resilient UI automation.

## Tech Stack
- Java 17
- Playwright for Java (1.49.0)
- TestNG (7.10.2)
- Gson (2.11.0)
- Maven

## Project Structure
- [pom.xml](pom.xml) - Dependencies and Surefire suite configuration
- [testng.xml](testng.xml) - TestNG suite configuration
- [SmartLocator.java](src/main/java/healing/SmartLocator.java) - Primary selector resolution with ranked semantic/attribute fallback recovery and healing event logging
- [TriageBundleWriter.java](src/main/java/healing/TriageBundleWriter.java) - Captures URL, page title, console errors, HTTP >= 400 responses, and healing logs as JSON
- [SelfHealingLocatorTest.java](src/test/java/tests/SelfHealingLocatorTest.java) - Verifies automatic recovery when a primary ID mutates on SauceDemo and validates triage output

## Running Tests
```bash
mvn clean test
```
