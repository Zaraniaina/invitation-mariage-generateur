package com.zid.view;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.theme.lumo.LumoUtility;
import com.zid.view.dashboard.DashboardView;
import com.zid.view.mariage.MariageView;
import com.zid.view.programme.ProgrammeView;
import com.zid.view.invite.InviteView;

/**
 * Layout principal avec menu latéral (Drawer).
 * Navigation : Dashboard, Mariage, Programme, Invités.
 */
public class MainLayout extends AppLayout {

    public MainLayout() {
        createHeader();
        createDrawer();
    }

    private void createHeader() {
        H1 logo = new H1("💍 Générateur d'Invitations");
        logo.addClassNames(LumoUtility.FontSize.LARGE, LumoUtility.Margin.NONE);

        HorizontalLayout header = new HorizontalLayout(new DrawerToggle(), logo);
        header.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        header.expand(logo);
        header.setWidthFull();
        header.addClassNames(LumoUtility.Padding.Horizontal.MEDIUM, LumoUtility.Padding.Vertical.SMALL);

        addToNavbar(header);
    }

    private void createDrawer() {
        VerticalLayout drawerLayout = new VerticalLayout();
        drawerLayout.setPadding(true);
        drawerLayout.setSpacing(true);
        drawerLayout.setWidthFull();

        // Navigation items
        RouterLink dashboardLink = createNavLink("📊 Tableau de bord", DashboardView.class);
        RouterLink mariageLink = createNavLink("💍 Mariage", MariageView.class);
        RouterLink programmeLink = createNavLink("📅 Programme", ProgrammeView.class);
        RouterLink invitesLink = createNavLink("👥 Invités", InviteView.class);

        drawerLayout.add(dashboardLink, mariageLink, programmeLink, invitesLink);

        addToDrawer(drawerLayout);
    }

    private RouterLink createNavLink(String text, Class<? extends com.vaadin.flow.component.Component> target) {
        RouterLink link = new RouterLink(text, target);
        link.getStyle().set("text-decoration", "none");
        return link;
    }
}