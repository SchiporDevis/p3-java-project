# Money Manager - Personal Budget Tracker

### Student
Schipor Devis

## Descriere
Aplicația ajută utilizatorul să-și gestioneze bugetul personal, să-și urmărească veniturile și cheltuielile, să obțină o imagine clară asupra situației financiare cu ajutorul unor tabele color-coded, progrese vizuale și analize financiare.

## Obiective

### Generale:
- ✅ Implementarea unei interfete grafice folosind JavaFX
- ✅ Gestionarea datelor într-o bază de date relațională (MySQL)
- ✅ Împărțirea codului în pachete, metode - clean code
- ✅ Documentarea codului folosind JavaDoc
- ✅ Testarea automată a proiectului prin scrierea de teste unitare

### Obiective referitoare la functionalitati:
- ✅ Gestionarea conturilor bancare (create, update, delete, view current balance)
- ✅ Implementarea unui sistem de categorii (income/expense) cu color-coding
- ✅ Gestionarea tranzacțiilor (add, delete, view by account with color-coded rows)
- ✅ Gestionarea bugetelor cu progres visual (color-coded: OK, CAUTION, WARNING, OVERSPENT)
- ✅ Gestionarea obiectivelor cu progres tracker și culori motivante (gray→yellow→blue→green)
- ✅ Analiză financiară pe dashboard cu statistici
- ✅ Filtrare și sortare a datelor financiare
- ✅ Rapoarte și indicatori financiari automati

### Obiectiv final:
Aplicație complet funcțională cu interfață grafică profesională, capabilă să stocheze și să analizeze date financiare reale într-o bază de date SQL cu vizualizări color-coded pentru ușor de scanat și intuitiv de înțeles.

## Arhitectura

### Pachete principale:
- **com.moneymanager** - Main application entry point
- **com.moneymanager.dao** - Data Access Objects (AccountDAO, TransactionDAO, BudgetDAO, GoalDAO, CategoryDAO, etc.)
- **com.moneymanager.service** - Business logic services (AccountService, TransactionService, BudgetService, GoalService, CategoryService)
- **com.moneymanager.model** - Domain models (Account, Transaction, Category, Budget, Goal, GoalContribution)
- **com.moneymanager.ui** - JavaFX controllers (AccountsController, TransactionsController, BudgetsController, GoalsController, CategoriesController, DashboardController, MainLayoutController)
- **com.moneymanager.util** - Utilities (ValidationUtils, FormatUtils, SceneNavigator)

### Modele principale:
- **Account** - Gestionează informațiile despre conturi financiare (name, initial_balance, current balance)
- **Transaction** - Reprezintă o operație de venit/cheltuiala (type, amount, date, category, account, description)
- **Category** - Clasifică tranzacțiile pe tipuri (INCOME/EXPENSE cu color-coding)
- **Budget** - Stabilește limite per categorie cu urmărire de progress (limit_amount, period, spent, remaining, status)
- **Goal** - Obiective de economisire cu progres vizual (target_amount, current_amount, deadline, progress%)
- **GoalContribution** - Contribuții la un obiectiv (goal_id, amount, date)

### Bază de date:
- MySQL cu 6 tabele principale
- Relații between tables (foreign keys)


## Tehnologii Folosite

- **JavaFX 21** - GUI Framework
- **MySQL** - Bază de date
- **JDBC** - Database connectivity
- **FXML** - UI markup language
- **Maven** - Build tool
- **Java 17+** - Programming language


