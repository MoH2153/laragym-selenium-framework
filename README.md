# LaraGym Admin — Selenium WebDriver Automation Framework

A clean, modular UI test automation framework built with **Java 21**, **Selenium WebDriver 4.40.0**, and **TestNG**, designed to validate core administrative workflows of the **LaraGym** SvelteKit web application.

---

## Architecture & Design Patterns

The framework follows the **Page Object Model (POM)** pattern to separate UI element locators and page interactions from test logic and assertions:
```text
laragym-selenium-framework/
├── src/
│   ├── main/java/com/laragym/
│   │   ├── base/
│   │   │   └── BasePage.java            # Centralized Explicit Waits, HTML5 & Toast validation helpers
│   │   └── pages/
│   │       ├── LoginPage.java           # Admin authentication page object
│   │       ├── PackagesPage.java        # Package creation, editing, deletion, and table pagination
│   │       └── SubscriptionsPage.java   # Subscription creation, Svelte-Select, and form controls
│   └── test/java/com/laragym/tests/
│       ├── BaseTest.java                # Shared WebDriver lifecycle & single-session admin login
│       ├── PackagesTest.java            # Functional, boundary, and CRUD test cases for Packages
│       └── SubscriptionsTest.java       # Functional, boundary, and negative tests for Subscriptions
├── testng.xml                           # Unified TestNG regression suite configuration
└── pom.xml                              # Maven dependencies and build configuration
```
### Key Technical Highlights
* **Asynchronous UI Handling (SvelteKit):** Eliminates flaky tests by replacing static sleeps with custom `WebDriverWait` conditions tailored for SvelteKit hydration, dynamic API dropdowns (`svelte-select`), and Skeleton UI toast notifications.
* **Single-Session Setup (`@BeforeClass`):** Authenticates once per test class to prevent session thrashing and significantly reduce suite execution time.
* **Multi-Layer Validation:** Verifies both client-side HTML5 constraint validation (`validationMessage`) and server-side API toast error messages.
* **Defect Traceability:** Blocked test cases caused by open application defects are explicitly documented and disabled (`enabled = false`) with corresponding bug IDs rather than deleted.

---

## Test Coverage Summary

### 1. Packages Module (`PackagesTest`)
| Test ID | Scenario | Type | Status |
| :--- | :--- | :--- | :--- |
| `US012-TC-008` | Create package with valid numeric price and multiple services | Positive | Pass |
| `US012-TC-002` | Reject package creation when Name is empty (HTML5 `required`) | Negative | Pass |
| `US012-TC-003` | Accept package Name at maximum boundary (`255` characters) | Boundary | Pass |
| `US012-TC-004` | Reject package Name exceeding boundary (`256` characters) | Boundary | Pass |
| `US012-TC-006` | Reject package creation without Billing Cycle | Negative | Pass |
| `US012-TC-009` | Reject package creation when Amount is missing | Negative | Pass |
| `US012-TC-010` | Ignore non-numeric characters in numeric Amount field | Negative | Pass |
| `US012-TC-019` | Edit existing package price and verify update confirmation | CRUD / E2E | Pass |
| `US012-TC-020` | Delete standalone package from paginated table | CRUD / E2E | Disabled (SPA table cache lag) |
| `US012-TC-001` | Create package with decimal price (`49.99`) | Boundary | Blocked (`BUG-06`) |
| `US012-TC-013` | Create package with zero services selected | Negative | Blocked (`BUG-02`) |

### 2. Subscriptions Module (`SubscriptionsTest`)
| Test ID | Scenario | Type | Status |
| :--- | :--- | :--- | :--- |
| `US019-TC-001` | Create valid subscription with User, Package, and Interval | Positive | Pass |
| `US019-TC-003` | Reject subscription creation without selecting a Package | Negative | Pass |
| `US019-TC-004` | Reject missing Interval via HTML5 `required` validation | Negative | Pass |
| `US019-TC-005` | Reject `Interval = 0` via HTML5 `min="1"` validation | Boundary | Pass |
| `US019-TC-006` | Reject negative `Interval = -2` via HTML5 `min="1"` validation | Boundary | Pass |
| `US019-TC-007` | Ignore non-numeric text in Interval field | Negative | Pass |
| `US019-TC-002` | Reject subscription submission without selecting a User | Negative | Blocked (`BUG-07`) |
| `US019-TC-008` | Cancel button redirects back to Subscriptions list | Navigation | Blocked (`BUG-08`) |

---

## Documented Application Defects (Blocked Cases)
* **`BUG-02`:** Submitting the New Package form without selecting at least one service triggers an unhandled frontend `TypeError`.
* **`BUG-06`:** Decimal package prices (e.g., `49.99`) are blocked on the frontend due to missing `step="any"` on the numeric input.
* **`BUG-07`:** Submitting the New Subscription form without selecting a user crashes the page instead of displaying a validation error.
* **`BUG-08`:** The `Cancel` button on `/subscriptions/new` is non-functional and fails to navigate back to `/subscriptions`.

---

## Prerequisites & Execution

### Prerequisites
* **Java Development Kit (JDK):** 21+
* **Apache Maven:** 3.8+
* **Browser:** Google Chrome (managed automatically by Selenium Manager)
* **Application Under Test:** LaraGym running locally at `http://localhost:5173` (Backend API at `http://localhost:8000`)

### Running the Suite
1. **Via IntelliJ IDEA:**
   Right-click `testng.xml` in the project root and select **Run '.../testng.xml'**.
2. **Via Maven CLI:**
   `mvn clean test -DsuiteXmlFile=testng.xml`
