# PayoutPlus

Etiqa payouts (claims, refunds, surplus, cashback) credited to an eMoney wallet, plus withdraw, reinvest and tracking.

SCSE 3203 Special Topics, Team 8 (UTM). Spring Boot 4.1.1 + Spring MVC + Thymeleaf + Bootstrap 5.
Phase 1: complete front end with sample data. No database yet.

## Run

- Windows: `.\mvnw.cmd spring-boot:run`

Open http://localhost:8080/etiqapayout/ and log in with a demo account (any password, or click the account on the login page):

| Username | Role |
|---|---|
| `admin` | Administrator |
| `customer` | Customer |
| `claims` | Claims Officer |
| `finance` | Financial Officer |

Withdrawal OTP for the demo: `123456` (set in `WalletController.DEMO_OTP`; the page does not show it).

## How a request flows

```
Browser -> AuthInterceptor (logged in? right role?) -> Controller -> Service (sample data) -> Model -> Thymeleaf view
```

- `config/AuthInterceptor` redirects to `/login` without a session, or to `/access-denied` for the wrong role.
- `config/NavigationMenu` holds the sidebar links per role. The home page cards use the same list.
- `config/GlobalModelAdvice` puts `currentUser`, `menu` and `currentPath` into every page.
- `templates/fragments/layout.html` is the shared head, top bar, sidebar, flash message, status badge and footer.
- Phase 2: each Service gets a DAO / repository and a database table instead of the hard-coded lists.

## File ownership

**Shared (Faateh commits first; tell the team before changing):**
`PayoutApplication.java`, `config/*`, `domain/Role.java`, `domain/SessionUser.java`, `domain/MenuItem.java`,
`controller/AuthController.java`, `templates/fragments/layout.html`, `templates/auth/login.html`,
`templates/home.html`, `templates/access-denied.html`, `static/css/style.css`, `pom.xml`, `application.properties`

| Member | Module | Java | Templates | URLs |
|---|---|---|---|---|
| Hady | M1 User & Role | `UserController`, `UserService`, `AppUser` | `users/` (user-list, user-form, user-role, profile) | `/users`, `/profile` |
| Hady | M7 Security & Fraud | `SecurityController`, `SecurityService`, `LoginRecord`, `SuspiciousActivity`, `SecurityLog` | `security/` (login-activity, suspicious-activity, security-logs) | `/security/...` |
| Harith | M3 Claims | `ClaimController`, `ClaimService`, `Claim`, `ClaimDocument` | `claims/` (claim-list, claim-form, claim-queue, claim-review, claim-decision) | `/claims`, `/claims/officer/...` |
| Harith | M8 Claims Analytics | `ClaimsAnalyticsController`, `ClaimsAnalyticsService`, `ClaimTrend` | `claims-analytics/` (claims-dashboard, processing-time, claims-trend) | `/claims-analytics/...` |
| Faateh | M5 Payout & Withdrawal | `WalletController`, `PayoutOfficerController`, `PayoutService`, `BankAccount`, `WalletTransaction`, `Payout`, `Withdrawal` | `payouts/` (wallet, bank-list, bank-form, withdraw-form, withdraw-otp, withdraw-result, payout-list, payout-form) | `/payouts/...`, `/payouts/officer/...` |
| Faateh | M4 Payout & Reconciliation | `PayoutAnalysisController`, `PayoutAnalysisService`, `TimelineStep`, `ReconciliationItem`, `PayoutReportRow` | `payout-analysis/` (payout-timeline, reconciliation, payout-report) | `/payout-analysis/...` |
| Ezmir | M6 Product & Reinvestment | `ProductController`, `ReinvestmentController`, `ProductService`, `ReinvestmentService`, `Product`, `Reinvestment` | `products/` (product-list, product-form), `reinvestments/` (reinvest-form, reinvest-list) | `/products`, `/reinvestments/...` |
| Ezmir | M2 Reinvestment Insights | `InsightController`, `InsightService`, `ReinvestmentAlert` | `insights/` (insight-dashboard, insight-history, insight-alerts) | `/insights/...` |

Each analysis module reads only its own pair's CRUD service (M7 -> the login and audit logs that belong to Pair A, M8 -> `ClaimService`, M4 -> `PayoutService`, M2 -> `ReinvestmentService`), following the "no shared tables between pairs" rule.
