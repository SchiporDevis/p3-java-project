package com.moneymanager.ui;

import com.moneymanager.service.*;
import com.moneymanager.util.FormatUtils;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

/**
 * Simple dashboard view showing quick stats.
 */
public class DashboardView extends VBox {

    public DashboardView(AccountService accountService,
                         TransactionService transactionService,
                         BudgetService budgetService,
                         GoalService goalService) {
        setPadding(new Insets(20));
        setSpacing(16);

        Label title = new Label("Dashboard");
        title.getStyleClass().add("label-title");

        GridPane cards = new GridPane();
        cards.setHgap(16);
        cards.setVgap(16);

        int accountsCount = accountService.getAll().size();
        double totalInitial = accountService.getAll().stream().mapToDouble(a -> a.getInitialBalance()).sum();
        double totalCurrent = accountService.getAll().stream()
                .mapToDouble(a -> accountService.getCurrentBalance(a.getId()))
                .sum();

        VBox accountsCard = card("Accounts", String.valueOf(accountsCount));
        VBox initialCard = card("Initial Total", FormatUtils.formatCurrency(totalInitial));
        VBox currentCard = card("Current Total", FormatUtils.formatCurrency(totalCurrent));

        cards.add(accountsCard, 0, 0);
        cards.add(initialCard, 1, 0);
        cards.add(currentCard, 0, 1);

        getChildren().addAll(title, cards);
    }

    private VBox card(String header, String value) {
        VBox box = new VBox();
        box.getStyleClass().add("card");
        box.setPadding(new Insets(16));
        box.setSpacing(8);

        Label h = new Label(header);
        h.getStyleClass().add("label-subtitle");
        Label v = new Label(value);
        v.getStyleClass().add("label-title");

        box.getChildren().addAll(h, v);
        return box;
    }
}