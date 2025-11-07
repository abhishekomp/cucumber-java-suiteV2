# Cucumber Properties Guide

## What is cucumber.properties?

`cucumber.properties` is a configuration file that allows you to configure Cucumber's runtime behavior without modifying your test runner code. It works with **both JUnit 4 and JUnit 5** based Cucumber projects.

## Location

Place this file in: `src/test/resources/cucumber.properties`

Cucumber automatically reads this file from the classpath at runtime.

## What Do We Achieve?

### 1. **Centralized Configuration**
Instead of hardcoding settings in your test runner, you configure them once in a properties file.

**Without cucumber.properties:**
```java
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "pretty, html:target/reports.html")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "org.example.stepdefs")
@ConfigurationParameter(key = FILTER_TAGS_PROPERTY_NAME, value = "@smoke")
public class CucumberSuiteTest {}
```

**With cucumber.properties:**
```java
@Suite
@IncludeEngines("cucumber")
public class CucumberSuiteTest {}
```

Much cleaner! Configuration is in `cucumber.properties`.

### 2. **Easy Report Generation**

```properties
cucumber.plugin=\
  pretty,\
  html:target/cucumber-reports/cucumber.html,\
  json:target/cucumber-reports/cucumber.json,\
  junit:target/cucumber-reports/cucumber.xml
```

This generates:
- **Pretty console output** with colors
- **HTML report** for visual inspection
- **JSON report** for CI/CD integration
- **JUnit XML** for test result tracking

### 3. **Tag-Based Filtering**

Run only specific tests without changing code:

```properties
# Run only smoke tests
cucumber.filter.tags=@smoke

# Run smoke OR regression tests
cucumber.filter.tags=@smoke or @regression

# Exclude work-in-progress tests
cucumber.filter.tags=not @wip

# Complex expression
cucumber.filter.tags=@smoke and not @slow
```

### 4. **Parallel Execution**

Enable parallel test execution:

```properties
cucumber.execution.parallel.enabled=true
cucumber.execution.parallel.config.strategy=dynamic
cucumber.execution.parallel.config.fixed.parallelism=4
```

### 5. **Environment-Specific Configuration**

You can override properties via:
- Command line: `mvn test -Dcucumber.filter.tags=@smoke`
- Environment variables
- System properties

## Common Properties Reference

| Property | Description | Example |
|----------|-------------|---------|
| `cucumber.plugin` | Report plugins | `pretty, html:target/report.html` |
| `cucumber.features` | Feature files location | `classpath:features` |
| `cucumber.glue` | Step definitions package | `org.example.stepdefs` |
| `cucumber.filter.tags` | Tag expressions | `@smoke or @regression` |
| `cucumber.filter.name` | Filter by scenario name | `.*login.*` |
| `cucumber.execution.dry-run` | Check for missing steps | `true` or `false` |
| `cucumber.execution.parallel.enabled` | Parallel execution | `true` or `false` |
| `cucumber.snippet-type` | Code snippet style | `camelcase` or `underscore` |
| `cucumber.publish.enabled` | Publish to Cucumber Reports | `true` or `false` |
| `cucumber.publish.quiet` | Suppress publish banner | `true` or `false` |

## Practical Examples

### Example 1: Generate HTML Reports

Add to `cucumber.properties`:
```properties
cucumber.plugin=pretty, html:target/cucumber-reports/cucumber.html
```

Run tests:
```bash
mvn test
```

View report: `target/cucumber-reports/cucumber.html`

### Example 2: Run Only Smoke Tests

Add to `cucumber.properties`:
```properties
cucumber.filter.tags=@smoke
```

Or override from command line:
```bash
mvn test -Dcucumber.filter.tags=@smoke
```

### Example 3: Dry Run (Check for Undefined Steps)

```properties
cucumber.execution.dry-run=true
```

This checks if all steps are implemented without actually running them.

### Example 4: Custom Snippet Style

```properties
cucumber.snippet-type=camelcase
```

When Cucumber finds undefined steps, it generates snippets in camelCase style:
```java
@When("I send a notification")
public void iSendANotification() {
    // Write code here
}
```

With `underscore` style:
```java
@When("I send a notification")
public void i_send_a_notification() {
    // Write code here
}
```

## JUnit 4 vs JUnit 5

### JUnit 4 Runner (Legacy)

```java
@RunWith(Cucumber.class)
@CucumberOptions(
    features = "src/test/resources/features",
    glue = "org.example.stepdefs",
    plugin = {"pretty", "html:target/reports.html"}
)
public class CucumberTest {}
```

Properties file can override these `@CucumberOptions`.

### JUnit 5 Platform (Modern)

```java
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "org.example.stepdefs")
public class CucumberSuiteTest {}
```

Properties file can override these `@ConfigurationParameter` annotations.

## Best Practices

1. **Use properties file for defaults** - Put common configuration in `cucumber.properties`
2. **Override when needed** - Use command line for specific runs: `-Dcucumber.filter.tags=@smoke`
3. **Version control** - Commit `cucumber.properties` to git
4. **Document settings** - Add comments explaining why certain properties are set
5. **Environment profiles** - Use Maven profiles for different environments

## Maven Integration

### Run with specific tags
```bash
mvn test -Dcucumber.filter.tags=@smoke
```

### Generate reports only
```bash
mvn test -Dcucumber.plugin="html:target/custom-report.html"
```

### Dry run
```bash
mvn test -Dcucumber.execution.dry-run=true
```

## Conclusion

`cucumber.properties` provides:
- ✅ Centralized configuration management
- ✅ Easier maintenance (change once, affects all runners)
- ✅ Better separation of concerns (config vs code)
- ✅ Flexibility to override settings
- ✅ Works with both JUnit 4 and JUnit 5

It's a best practice to use this file in any Cucumber project!

