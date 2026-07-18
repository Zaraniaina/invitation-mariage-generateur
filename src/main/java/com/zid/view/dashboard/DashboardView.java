package com.zid.view.dashboard;

import com.zid.entity.Mariage;
import com.zid.service.DashboardService;
import com.zid.view.MainLayout;
import com.zid.view.mariage.MariageView;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;

import java.time.format.DateTimeFormatter;

/**
 * Vue du tableau de bord affichant les statistiques du mariage.
 */
@Route(value = "", layout = MainLayout.class)
@PageTitle("Tableau de bord")
public class DashboardView extends VerticalLayout {

    private final DashboardService dashboardService;

    public DashboardView(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassNames(LumoUtility.Padding.MEDIUM);

        // Titre
        H2 title = new H2("📊 Tableau de bord");
        title.addClassNames(LumoUtility.Margin.Bottom.MEDIUM);
        add(title);

        // Charger et afficher les stats
        refreshStats();
    }

    private void refreshStats() {
        removeAll();
        H2 title = new H2("📊 Tableau de bord");
        title.addClassNames(LumoUtility.Margin.Bottom.MEDIUM);
        add(title);

        // Récupérer les stats
        long totalInvites = dashboardService.getTotalInvites();
        int totalPersonnes = dashboardService.getTotalPersonnes();
        long tablesUtilisees = dashboardService.getTablesUtilisees();
        long activitesCount = dashboardService.getActivitesCount();

        var dateMariageOpt = dashboardService.getDateMariage();
        var mariageOpt = dashboardService.getMariage();

        // Cards statistiques
        HorizontalLayout cardsLayout = new HorizontalLayout();
        cardsLayout.setWidthFull();
        cardsLayout.setSpacing(true);
        cardsLayout.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.START);
        cardsLayout.addClassNames(LumoUtility.Gap.MEDIUM, LumoUtility.FlexWrap.WRAP);

        cardsLayout.add(
                createStatCard("👥", "Invités", String.valueOf(totalInvites), "Nombre total d'invités"),
                createStatCard("👤", "Personnes", String.valueOf(totalPersonnes), "Total personnes invitées"),
                createStatCard("🪑", "Tables", String.valueOf(tablesUtilisees), "Tables utilisées"),
                createStatCard("📅", "Activités", String.valueOf(activitesCount), "Éléments du programme"));

        add(cardsLayout);

        // Info mariage
        if (mariageOpt.isPresent()) {
            Mariage mariage = mariageOpt.get();
            HorizontalLayout mariageInfo = new HorizontalLayout();
            mariageInfo.setSpacing(true);
            mariageInfo.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
            mariageInfo.addClassNames(LumoUtility.Margin.Top.MEDIUM);

            Span mariageLabel = new Span("💍 Mariage : " + mariage.getNomMari() + " & " + mariage.getNomMariee());
            mariageLabel.addClassNames(LumoUtility.FontWeight.BOLD, LumoUtility.FontSize.LARGE);

            Span dateLabel = new Span();
            if (dateMariageOpt.isPresent()) {
                dateLabel.setText("📅 Le " + dateMariageOpt.get().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) +
                        " à " + mariage.getLieuMariage());
            }
            dateLabel.addClassNames(LumoUtility.TextColor.SECONDARY);

            mariageInfo.add(mariageLabel, dateLabel);
            add(mariageInfo);
        } else {
            HorizontalLayout noMariage = new HorizontalLayout();
            noMariage.addClassNames(LumoUtility.Margin.Top.MEDIUM, LumoUtility.Padding.MEDIUM,
                    LumoUtility.Background.CONTRAST_10, LumoUtility.BorderRadius.MEDIUM);

            Span msg = new Span("⚠️ Aucun mariage configuré. ");
            msg.addClassNames(LumoUtility.TextColor.ERROR);

            Button btnAdd = new Button("Ajouter un mariage", VaadinIcon.PLUS.create());
            btnAdd.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            btnAdd.addClickListener(e -> getUI().ifPresent(ui -> ui.navigate(MariageView.class)));

            noMariage.add(msg, btnAdd);
            add(noMariage);
        }
    }

    private VerticalLayout createStatCard(String icon, String title, String value, String description) {
        VerticalLayout card = new VerticalLayout();
        card.setSpacing(false);
        card.setPadding(true);
        card.setAlignItems(FlexComponent.Alignment.CENTER);
        card.getStyle().set("display", "flex");
        card.getStyle().set("flex", "1");
        card.getStyle().set("min-width", "200px");
        card.getStyle().set("background", "var(--lumo-contrast-5)");
        card.getStyle().set("border-radius", "var(--lumo-border-radius-l)");
        card.getStyle().set("box-shadow", "var(--lumo-box-shadow-xs)");

        Span iconSpan = new Span(icon);
        iconSpan.addClassNames(LumoUtility.FontSize.XXXLARGE);

        Span valueSpan = new Span(value);
        valueSpan.addClassNames(LumoUtility.FontSize.XXXLARGE, LumoUtility.FontWeight.BOLD,
                LumoUtility.TextColor.PRIMARY);

        Span titleSpan = new Span(title);
        titleSpan.addClassNames(LumoUtility.FontWeight.MEDIUM, LumoUtility.TextColor.SECONDARY);

        Span descSpan = new Span(description);
        descSpan.addClassNames(LumoUtility.FontSize.SMALL, LumoUtility.TextColor.SECONDARY);

        card.add(iconSpan, valueSpan, titleSpan, descSpan);
        return card;
    }
}
