# UI Automation Framework — Java

A robust UI automation framework built with **Selenium**, **Java 17**, **Cucumber (BDD)**, **JUnit 5**, and **Allure** reporting, managed with **Gradle**.

---

## 🗂 Project Structure

```
ui-automation-framework/
├── src/
│   ├── main/java/com/automation/
│   │   ├── pages/
│   │   │   ├── BasePage.java         # Abstract POM base class
│   │   │   └── LoginPage.java        # Example Page Object
│   │   └── utils/
│   │       ├── ConfigManager.java    # Loads config from gradle.properties
│   │       ├── DriverFactory.java    # ThreadLocal WebDriver manager
│   │       └── WaitHelper.java       # Explicit wait utilities
│   └── test/
│       ├── java/com/automation/
│       │   ├── runner/
│       │   │   └── TestRunner.java   # JUnit 5 Cucumber runner
│       │   ├── steps/
│       │   │   └── LoginSteps.java   # Step definitions
│       │   ├── support/
│       │   │   └── Hooks.java        # Before/After hooks
│       │   └── utils/
│       │       ├── DriverFactoryTest.java
│       │       └── ConfigManagerTest.java
│       └── resources/
│           ├── cucumber.properties
│           └── features/
│               └── login.feature
├── build.gradle
├── gradle.properties             # Config & browser settings
├── settings.gradle
└── .gitignore
```

---

## 🚀 Full Setup Guide (WSL)

### Step 1 — Install Java 17 on WSL

```bash
# Update package list
sudo apt update

# Install Java 17 (Eclipse Temurin — recommended)
sudo apt install -y wget apt-transport-https

wget -qO - https://packages.adoptium.net/artifactory/api/gpg/key/public | sudo gpg --dearmor -o /etc/apt/trusted.gpg.d/adoptium.gpg

echo "deb https://packages.adoptium.net/artifactory/deb $(lsb_release -cs) main" | sudo tee /etc/apt/sources.list.d/adoptium.list

sudo apt update
sudo apt install -y temurin-17-jdk

# Verify
java -version
# Expected: openjdk version "17.x.x"

javac -version
# Expected: javac 17.x.x
```

---

### Step 2 — Install Gradle on WSL

```bash
# Install SDKMAN (easiest way to manage Gradle/Java versions)
curl -s "https://get.sdkman.io" | bash
source ~/.bashrc

# Install Gradle
sdk install gradle 8.6

# Verify
gradle --version
# Expected: Gradle 8.6
```

---

### Step 3 — Install Allure CLI

```bash
# Via SDKMAN
sdk install allure

# Verify
allure --version
```

---

### Step 4 — Install Chrome on WSL

```bash
wget https://dl.google.com/linux/direct/google-chrome-stable_current_amd64.deb
sudo apt install -y ./google-chrome-stable_current_amd64.deb

# Verify
google-chrome --version
```

> **Note:** WebDriverManager (included as dependency) auto-downloads the matching `chromedriver` binary — no manual setup needed.

---

### Step 5 — Verify your GitHub SSH connection

```bash
ssh -T git@github.com
# Expected: Hi Malconb! You've successfully authenticated...
```

If it fails:
```bash
eval "$(ssh-agent -s)"
ssh-add ~/.ssh/id_rsa    # or id_ed25519
ssh -T git@github.com
```

---

### Step 6 — Create a new repo on GitHub

1. Go to https://github.com/new
2. Name it: `ui-automation-framework` (or your preferred name)
3. Leave it empty (no README, no .gitignore)
4. Copy the SSH URL: `git@github.com:Malconb/<repo-name>.git`

---

### Step 7 — Clone and set up the project

```bash
cd ~/projects

# Create folder and init git
mkdir ui-automation-framework
cd ui-automation-framework
git init

# Copy all generated project files here (preserving folder structure)

# Add remote
git remote add origin git@github.com:Malconb/ui-automation-framework.git
```

---

### Step 8 — Configure your settings

Edit `gradle.properties` with your app's values:

```properties
BASE_URL=https://your-app-url.com
HEADLESS=true
```

For test credentials, pass them as system properties at runtime (safer than storing in files):

```bash
./gradlew test -DTEST_USER_EMAIL=user@example.com -DTEST_USER_PASSWORD=secret
```

---

### Step 9 — Build the project

```bash
# Download dependencies and compile
./gradlew build

# Or just compile without running tests
./gradlew compileTestJava
```

---

### Step 10 — Run tests

```bash
# Run ALL tests (Cucumber BDD + JUnit unit tests)
./gradlew test

# Run only Cucumber BDD tests (via runner)
./gradlew test --tests "com.automation.runner.TestRunner"

# Run only unit tests
./gradlew test --tests "com.automation.utils.*"

# Run with a specific tag
./gradlew test -Dcucumber.filter.tags="@smoke"

# Run in headed mode (visible browser)
./gradlew test -DHEADLESS=false
```

---

### Step 11 — Generate and view Allure report

```bash
# Generate HTML report
./gradlew allureReport

# Open the report
./gradlew allureServe

# Or manually
allure serve build/allure-results
```

> **WSL tip:** If the browser doesn't open automatically:
> ```bash
> explorer.exe build/allure-report/index.html
> ```

---

### Step 12 — First push to GitHub

```bash
git add .
git commit -m "feat: initial Java framework setup with Selenium, Cucumber, JUnit5 & Allure"
git push -u origin main
```

---

## 📝 Adding New Tests

### 1. Create a Feature file
```gherkin
# src/test/resources/features/search.feature
@search
Feature: Search

  @smoke
  Scenario: Search returns results
    Given I am on the home page
    When I search for "automation"
    Then I should see results
```

### 2. Create a Page Object
```java
// src/main/java/com/automation/pages/SearchPage.java
public class SearchPage extends BasePage {
    private final By searchInput = By.cssSelector("input[type='search']");

    public SearchPage(WebDriver driver) { super(driver); }

    public void search(String term) { type(searchInput, term); }

    @Override
    public boolean isPageDisplayed() { return isDisplayed(searchInput); }
}
```

### 3. Create Step Definitions
```java
// src/test/java/com/automation/steps/SearchSteps.java
public class SearchSteps {
    private SearchPage searchPage;

    @Given("I am on the home page")
    public void iAmOnTheHomePage() {
        searchPage = new SearchPage(DriverFactory.getDriver());
        searchPage.navigateTo("/");
    }

    @When("I search for {string}")
    public void iSearchFor(String term) {
        searchPage.search(term);
    }
}
```

---

## 🏷 Available Tags

| Tag | Purpose |
|---|---|
| `@smoke` | Fast critical-path tests |
| `@regression` | Full regression suite |
| `@login` | Login-related tests |
| `@wip` | Work in progress — excluded from runs |

---

## 🛠 Useful Gradle Commands

| Command | Description |
|---|---|
| `./gradlew test` | Run all tests |
| `./gradlew test --tests "*.TestRunner"` | Run only Cucumber |
| `./gradlew test -Dcucumber.filter.tags="@smoke"` | Filter by tag |
| `./gradlew test -DHEADLESS=false` | Headed browser |
| `./gradlew allureReport` | Generate Allure HTML |
| `./gradlew allureServe` | Serve live Allure report |
| `./gradlew clean` | Clean build artifacts |
| `./gradlew dependencies` | Show dependency tree |
