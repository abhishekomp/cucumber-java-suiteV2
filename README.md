# Cucumber Java Suite - JUnit 5 Starter Project

A reference starter project demonstrating **Behavior-Driven Development (BDD)** using **Cucumber** with **JUnit 5** integration. This project showcases modern test automation practices with the latest JUnit Platform Suite API.

---

## 📋 Table of Contents

- [Overview](#overview)
- [Technologies](#technologies)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
- [Running Tests](#running-tests)
- [Key Components](#key-components)
- [Understanding the Code](#understanding-the-code)
- [Adding New Tests](#adding-new-tests)
- [Resources](#resources)

---

## 🎯 Overview

This project serves as a **starter template** for teams wanting to implement BDD testing with Cucumber and JUnit 5. It demonstrates:

- ✅ Cucumber integration with JUnit 5 Platform
- ✅ Modern JUnit Platform Suite API (`@Suite`, `@IncludeEngines`)
- ✅ Step definitions with parameter injection
- ✅ Feature file organization
- ✅ Maven-based project structure
- ✅ Clean separation of test concerns

---

## 🛠 Technologies

| Technology | Version | Purpose |
|-----------|---------|---------|
| **Java** | 17 | Programming language |
| **Maven** | 3.x+ | Build tool and dependency management |
| **Cucumber** | 7.14.0 | BDD framework |
| **JUnit Jupiter** | 5.10.1 | Test assertions and annotations |
| **JUnit Platform Suite** | 1.10.1 | Test suite orchestration |

---

## 📁 Project Structure

```
cucumber-java-suite/
├── pom.xml                          # Maven configuration
├── README.md                        # This file
└── src/
    ├── main/
    │   └── java/                    # Application code (if any)
    └── test/
        ├── java/
        │   └── org/example/
        │       ├── SanityTests.java              # Basic JUnit 5 test
        │       ├── runner/
        │       │   └── CucumberSuiteTest.java    # Cucumber test runner
        │       └── stepdefs/
        │           └── NotificationSteps.java    # Step definitions
        └── resources/
            └── features/
                └── message.feature               # Gherkin feature files
```

---

## ✅ Prerequisites

Before running this project, ensure you have:

- **Java Development Kit (JDK) 17** or higher
  - Check: `java -version`
- **Apache Maven 3.6+**
  - Check: `mvn -version`
- **IDE** (Optional but recommended):
  - IntelliJ IDEA with Cucumber plugin
  - VS Code with Cucumber extension
  - Eclipse with Cucumber Eclipse Plugin

---

## 🚀 Getting Started

### 1. Clone the Repository

```bash
git clone <your-repository-url>
cd cucumber-java-suite
```

### 2. Install Dependencies

```bash
mvn clean install
```

This will download all required dependencies defined in `pom.xml`.

---

## ▶️ Running Tests

### Run All Tests

```bash
mvn test
```

This executes:
- Cucumber scenarios via `CucumberSuiteTest`
- Standard JUnit 5 tests like `SanityTests`

### Run Specific Test Class

```bash
mvn test -Dtest=CucumberSuiteTest
```

### Run from IDE

- **IntelliJ IDEA**: Right-click on `CucumberSuiteTest.java` → Run
- **Feature File**: Right-click on `message.feature` → Run

### View Test Reports

After running tests, reports are generated in:
```
target/surefire-reports/
```

---

## 🔑 Key Components

### 1. Test Runner (`CucumberSuiteTest.java`)

```java
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "org.example.stepdefs")
public class CucumberSuiteTest {}
```

**Explanation:**
- `@Suite`: Marks this as a JUnit 5 Platform Suite
- `@IncludeEngines("cucumber")`: Uses the Cucumber test engine
- `@SelectClasspathResource("features")`: Points to feature files location
- `@ConfigurationParameter`: Specifies where step definitions are located

### 2. Feature File (`message.feature`)

```gherkin
Feature: Notification Feature

  Scenario: Successful notification scenario
    When I send a notification with "Test message" to "alice@example.com"
    Then the response should contain "Test message"
```

**Explanation:**
- Written in **Gherkin** syntax (human-readable)
- Describes behavior from user perspective
- `When`: Action/trigger step
- `Then`: Verification/assertion step

### 3. Step Definitions (`NotificationSteps.java`)

```java
@When("I send a notification with {string} to {string}")
public void i_send_a_notification_with_to(String message, String recipient) {
    System.out.format("Sending '%s' to %s%n", message, recipient);
    lastMessage = message;
}

@Then("the response should contain {string}")
public void the_response_should_contain(String expectedMessage) {
    assertTrue(lastMessage != null && lastMessage.contains(expectedMessage),
        "Actual lastMessage was: " + lastMessage);
}
```

**Explanation:**
- Maps Gherkin steps to Java methods
- `{string}`: Cucumber expression for parameter extraction
- `%n`: Platform-independent newline character
- Uses JUnit 5 assertions (`assertTrue`)

---

## 📚 Understanding the Code

### Why JUnit 5 Platform Suite?

This project uses the **modern JUnit 5 Platform Suite API** instead of the older JUnit 4 runner (`@RunWith`). Benefits include:

- ✅ Native JUnit 5 integration
- ✅ Better IDE support
- ✅ More flexible configuration options
- ✅ Future-proof approach

### Maven Dependencies Explained

```xml
<!-- Cucumber with Java support -->
<dependency>
    <groupId>io.cucumber</groupId>
    <artifactId>cucumber-java</artifactId>
</dependency>

<!-- Cucumber JUnit Platform Engine -->
<dependency>
    <groupId>io.cucumber</groupId>
    <artifactId>cucumber-junit-platform-engine</artifactId>
</dependency>

<!-- JUnit 5 for assertions -->
<dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter</artifactId>
</dependency>

<!-- JUnit Platform Suite for @Suite annotation -->
<dependency>
    <groupId>org.junit.platform</groupId>
    <artifactId>junit-platform-suite</artifactId>
</dependency>
```

---

## ➕ Adding New Tests

### Step 1: Create a Feature File

Create a new file in `src/test/resources/features/`:

```gherkin
# login.feature
Feature: User Login

  Scenario: Successful login
    Given a user exists with username "john" and password "secret"
    When I login with username "john" and password "secret"
    Then I should see the dashboard
```

### Step 2: Create Step Definitions

Create a new class in `src/test/java/org/example/stepdefs/`:

```java
package org.example.stepdefs;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;

public class LoginSteps {
    
    @Given("a user exists with username {string} and password {string}")
    public void a_user_exists(String username, String password) {
        // Implementation
    }
    
    @When("I login with username {string} and password {string}")
    public void i_login(String username, String password) {
        // Implementation
    }
    
    @Then("I should see the dashboard")
    public void i_should_see_dashboard() {
        // Implementation
    }
}
```

### Step 3: Run Tests

```bash
mvn test
```

The Cucumber runner will automatically discover and execute your new scenarios!

---

## 📖 Resources

### Official Documentation

- [Cucumber Documentation](https://cucumber.io/docs/cucumber/)
- [Cucumber Java](https://cucumber.io/docs/installation/java/)
- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)
- [Cucumber Expressions](https://cucumber.io/docs/cucumber/cucumber-expressions/)

### Tutorials & Guides

- [Gherkin Syntax Reference](https://cucumber.io/docs/gherkin/reference/)
- [Best Practices for BDD](https://cucumber.io/docs/bdd/)
- [Maven Surefire Plugin](https://maven.apache.org/surefire/maven-surefire-plugin/)

---

## 🤝 Contributing

This is a starter template - feel free to:

1. Fork the repository
2. Add more example scenarios
3. Implement additional step definitions
4. Share improvements

---

## 📝 License

This project is open source and available under the [MIT License](LICENSE).

---

## 💡 Tips & Best Practices

1. **Keep scenarios focused**: Each scenario should test one specific behavior
2. **Use meaningful names**: Feature and scenario names should describe business value
3. **Reuse step definitions**: Write generic, reusable step definitions
4. **Organize by domain**: Group related features in subdirectories
5. **Use backgrounds**: For common Given steps across scenarios
6. **Data tables**: Use Cucumber data tables for complex test data
7. **Hooks**: Use `@Before` and `@After` hooks for setup/teardown

---

## 📞 Support

For questions or issues:
- Check the [Cucumber community](https://cucumber.io/community/)
- Review [JUnit 5 documentation](https://junit.org/junit5/)
- Open an issue in this repository

---

**Happy Testing! 🎉**

