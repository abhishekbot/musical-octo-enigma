# Helios Expense Tracker — Dark Fintech Desktop Dashboard

A desktop Expense Tracker application built in **Java Swing** with a **Helios Investments dark fintech aesthetic**. Designed and configured for **VS Code** with the **Extension Pack for Java** and standard Maven tooling.

---

## Visual Design & Aesthetics

- **Dark Charcoal / Gradient Background**: Deep `#0D0B10` to `#1A1720` background gradient with subtle radial purple/magenta ambient glows (`#7C4DFF`, `#B565D8`).
- **Rounded Cards with Soft Drop Shadows**: Custom-painted `CardPanel` extending `JPanel` using `Graphics2D` and `RoundRectangle2D` (corner radius 18px) with 4-stage layered semi-transparent drop shadows.
- **Left Sidebar Navigation**: Navigation buttons with custom geometric icons (`Dashboard`, `Transactions`, `Categories`, `Budget`, `Analysis`, `Reports`, `Settings`) and an active purple-to-magenta gradient pill with a glowing white dot.
- **Top Bar**: Greeting (`"Welcome back, Alex Vance"`), current date, interactive notification bell with unread badge, and glowing user profile avatar.
- **Clean Typography**: High-DPI anti-aliased Segoe UI / Inter hierarchy with display, title, header, body, and caption weights.

---

## Smooth Transitions & Animation Logic

All animations are driven by `javax.swing.Timer` executing on the Swing Event Dispatch Thread (EDT) at ~60 FPS (16ms interval) using eased value interpolation:

### 1. Easing Curve (Ease-Out Cubic)
Implemented in [`AnimationUtils.java`](src/main/java/com/expensetracker/theme/AnimationUtils.java):
$$f(t) = 1 - (1 - t)^3, \quad t \in [0, 1]$$
- Starts briskly and glides to a stop smoothly, providing a natural mechanical feel without jarring deceleration.

### 2. Animated Number Counters
Implemented in [`AnimatedCounterLabel.java`](src/main/java/com/expensetracker/view/components/AnimatedCounterLabel.java):
- When values change or views load, numbers count up/down from previous values to the target over 600–750ms.
- Formula:
  $$\text{value}(t) = \text{startVal} + (\text{targetVal} - \text{startVal}) \times \text{easeOutCubic}(t)$$

### 3. Sidebar View Transitions (Slide + Fade)
Implemented in [`SlideTransitionPanel.java`](src/main/java/com/expensetracker/view/components/SlideTransitionPanel.java):
- Takes buffered snapshots of current and incoming panels.
- Simultaneously fades out the old panel while sliding the new panel upward (+25px to 0px) and fading it in.

### 4. Color & Elevation Lerp on Hover
Implemented in [`CardPanel.java`](src/main/java/com/expensetracker/view/components/CardPanel.java) and [`GradientButton.java`](src/main/java/com/expensetracker/view/components/GradientButton.java):
- Smoothly blends background and border colors on mouse enter/exit:
  $$\text{Color}_{\text{current}} = \text{lerpColor}(\text{Color}_{\text{base}}, \text{Color}_{\text{hover}}, \text{easeOutCubic}(t))$$

### 5. Progressive Chart Reveal
Implemented in [`AnalysisView.java`](src/main/java/com/expensetracker/view/panels/AnalysisView.java):
- Dispatches spending curve data points progressively over a timed sequence to produce an interactive line draw effect.

---

## Core Features

1. **Dashboard**
   - 4 animated stat cards: **Total Balance**, **Monthly Income**, **Monthly Expenses**, **Savings Rate (%)**.
   - Spending trajectory line chart + Category distribution donut chart.
   - Recent transactions table with category pills and quick `+ Add Expense` action.

2. **Transactions**
   - Full CRUD: Add, Edit, and Delete transactions.
   - Live search bar and filtering by category and type (`EXPENSE` vs `INCOME`).
   - Modal dialog with validation for amount, category, date, payment method, and notes.
   - One-click **Export to CSV**.

3. **Expense Categories**
   - Predefined categories with icons and color tags (`Food & Dining`, `Transportation`, `Housing & Bills`, `Shopping`, `Entertainment`, `Healthcare`, `Investments`, `Salary`, `Freelance`).
   - Category-wise spend cards showing current month expenditures.
   - Ability to add custom categories with custom icons and color tags.

4. **Budget Monitor**
   - Set monthly spending limits per category.
   - Animated progress bars ([`CustomProgressBar.java`](src/main/java/com/expensetracker/view/components/CustomProgressBar.java)) that dynamically change color:
     - **Green (`#00E676`)**: $< 70\%$ budget consumed
     - **Amber (`#FFB74D`)**: $70\% - 90\%$ budget consumed
     - **Coral Red (`#FF5252`)**: $> 90\%$ budget consumed / overbudget
   - Automatic visual warning alert banner when spending thresholds are breached.

5. **Graphs & Analysis (JFreeChart)**
   - Styled dark-themed charts with anti-aliasing and transparent plot backgrounds.
   - **Line Chart**: Spending trajectory with progressive point reveal.
   - **Bar Chart**: Income vs Expenses monthly comparison.
   - **Donut Chart**: Category distribution breakdown with vibrant neon/pastel slices.
   - Time-range filters: 3 Months, 6 Months, 1 Year.

6. **Monthly Review & Export (Reports)**
   - Auto-generated month-end review card: Total spent, net savings, budget adherence %, MoM comparison vs previous month, and top 3 categories.
   - **Export as PDF**: Generates a formatted PDF report with summary metrics and tables via OpenPDF.
   - **Export as Image**: Captures the summary card as a PNG image via Java2D.

7. **AI Financial Intelligence (Dual-Mode)**
   - **Offline Intelligence Engine (Default)**: Fully functional without an internet connection or API key. Analyzes your transactions to detect anomalies, rate budget health, provide category reduction strategies, and calculate financial health scores.
   - **Google Gemini 1.5 Flash Cloud AI (Optional)**: Provide a Gemini API key in Settings to unlock deep natural language conversation, tailored wealth coaching, and personalized savings strategies.
   - **AI Advisor Screen**: Dedicated conversational interface with prompt chips (*"Audit my spending habits"*, *"Where can I save $200?"*, *"Are any categories exceeding budget?"*), custom dark purple chat bubbles, and an animated typing indicator.
   - **Quick Add with AI**: Direct natural language transaction entry from the Dashboard (e.g., *"Spent $45 on dinner at Olive Garden yesterday with credit card"*).
   - **AI Executive Health Audit**: Embedded in the Reports view for one-click comprehensive financial diagnostic reports.

8. **Data Persistence (SQLite)**
   - Zero-configuration local database stored in `expense_tracker.db`.
   - Uses absolute path resolution so data updates are permanently retained across sessions regardless of how the app is launched.
   - User profile customization and multi-currency selector (`$`, `€`, `£`, `₹`, `¥`).

---

## How to Run the Application

### Option 1: Run Without VS Code (Double-Click Launchers)
You don't need VS Code or any IDE open to run Helios Expense Tracker:
1. Open the folder in Windows File Explorer:
   ```
   C:\Users\ABHISHEK\.gemini\antigravity\scratch\expense-tracker
   ```
2. Double-click either:
   - **`run-silent.vbs`** *(Recommended)*: Launches the application silently in the background without showing any command prompt window.
   - **`run.bat`**: Standard batch launcher with console logs.
   - Or double-click the packaged Fat JAR directly: `target\expense-tracker-1.0.0.jar`.

### Option 2: Run in VS Code
1. Open the project folder in VS Code.
2. Ensure the **Extension Pack for Java** is installed.
3. Press **F5** or go to **Run & Debug** and click **"Launch Helios Expense Tracker"**.
4. Or run from the integrated terminal:
   ```bash
   mvn exec:java
   ```

---

## Architecture & Package Structure

```
com.expensetracker/
├── Main.java                          # App entry point & system AA configuration
├── ai/                                # Financial AI & NLP Engine
│   ├── AIService.java                 # Central AI dispatcher (Gemini Cloud + Offline Engine)
│   ├── GeminiClient.java              # Native Java 17 HttpClient connection to Gemini 1.5 Flash
│   ├── OfflineFinancialAdvisor.java   # Rule-based & statistical financial analysis engine
│   ├── NaturalLanguageParser.java     # Financial NLP parser (amount, category, date, payment method)
│   └── AIChatMessage.java             # Chat entity model
├── model/                             # Data entities
│   ├── Transaction.java
│   ├── Category.java
│   ├── Budget.java
│   └── MonthlySummary.java
├── dao/                               # Persistence layer (SQLite)
│   ├── DatabaseManager.java           # Canonical path resolution & schema initialization
│   ├── TransactionDAO.java
│   ├── CategoryDAO.java
│   ├── BudgetDAO.java
│   └── SettingsDAO.java
├── theme/                             # Palette, typography & easing math
│   ├── ThemeColors.java
│   ├── ThemeFonts.java
│   ├── AnimationUtils.java
│   └── FormatUtils.java
├── controller/                        # MVC Controller
│   └── ExpenseTrackerController.java
└── view/                              # Presentation & Swing components
    ├── MainFrame.java
    ├── TopBarPanel.java
    ├── SidebarPanel.java
    ├── components/
    │   ├── CardPanel.java
    │   ├── StatCard.java
    │   ├── AnimatedCounterLabel.java
    │   ├── GradientButton.java
    │   ├── SidebarButton.java
    │   ├── CustomProgressBar.java
    │   ├── ModernScrollBarUI.java
    │   ├── ModernTable.java
    │   ├── ModernTextField.java
    │   ├── SlideTransitionPanel.java
    │   ├── ChartThemeHelper.java
    │   ├── AIChatBubble.java
    │   ├── TransactionDialog.java
    │   ├── BudgetDialog.java
    │   └── CategoryDialog.java
    └── panels/
        ├── DashboardView.java         # With Quick Add with AI bar
        ├── TransactionsView.java
        ├── CategoriesView.java
        ├── BudgetView.java
        ├── AnalysisView.java
        ├── ReportsView.java           # With AI Executive Health Audit
        ├── AIAdvisorView.java         # Interactive AI financial chat screen
        └── SettingsView.java          # Multi-currency & Gemini API key configuration
```
