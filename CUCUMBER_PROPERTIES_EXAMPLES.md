# Example: Running Only Smoke Tests with cucumber.properties

## Scenario 1: Run ALL tests (default)

When `cucumber.properties` has no filter:
```bash
mvn test
```
Result: Runs all 7 scenarios

## Scenario 2: Run ONLY @smoke tests

### Option A: Using cucumber.properties
Edit `src/test/resources/cucumber.properties` and uncomment:
```properties
cucumber.filter.tags=@smoke
```

Then run:
```bash
mvn test
```
Result: Runs only 1 scenario (the data table scenario tagged with @smoke)

### Option B: Override from command line (RECOMMENDED)
Keep cucumber.properties with default settings, but override when needed:
```bash
mvn test -Dcucumber.filter.tags=@smoke
```
Result: Runs only @smoke tagged scenarios

## Scenario 3: Complex tag expressions

Run smoke OR regression tests:
```bash
mvn test -Dcucumber.filter.tags="@smoke or @regression"
```

Run smoke tests but exclude slow ones:
```bash
mvn test -Dcucumber.filter.tags="@smoke and not @slow"
```

## Viewing the Generated Reports

After running `mvn test`, you now have:

1. **HTML Report**: `target/cucumber-reports/cucumber.html`
   - Open in browser for visual test results
   - Shows passed/failed scenarios with details
   - Includes step-by-step execution

2. **JSON Report**: `target/cucumber-reports/cucumber.json`
   - Machine-readable format
   - Used for CI/CD integration
   - Can be processed by other tools

3. **Console Output**: Enhanced with "pretty" plugin
   - Shows step execution in real-time
   - Color-coded (in terminals that support it)
   - Includes step definitions location

## Try It Yourself!

1. Open terminal and run:
   ```bash
   cd /Users/kjss920/ideaProjects/cucumber-java-suite
   mvn test -Dcucumber.filter.tags=@smoke
   ```

2. Check the output - you should see only 1 scenario run

3. Open the HTML report:
   ```bash
   open target/cucumber-reports/cucumber.html
   ```

This is the power of `cucumber.properties` + command-line overrides!

