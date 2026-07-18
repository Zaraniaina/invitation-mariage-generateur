package com.zid.view.invite;

import com.zid.entity.Invite;
import com.zid.service.InviteService;
import com.zid.view.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;

/**
 * Vue pour la gestion des invités (CRUD + Recherche + Tri par table).
 */
@Route(value = "invites", layout = MainLayout.class)
@PageTitle("Gestion des Invités")
public class InviteView extends VerticalLayout {

    private final InviteService inviteService;
    private final Grid<Invite> grid = new Grid<>(Invite.class, false);
    private TextField searchField = new TextField();

    public InviteView(InviteService inviteService) {
        this.inviteService = inviteService;
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassNames(LumoUtility.Padding.MEDIUM);

        configureGrid();
        configureSearch();

        HorizontalLayout toolbar = createToolbar();
        add(new H2("👥 Gestion des Invités"), toolbar, searchField, grid);

        refreshGrid();
    }

    private void configureGrid() {
        grid.addColumn(Invite::getNomInvite).setHeader("Nom de l'invité").setAutoWidth(true).setFlexGrow(1);
        grid.addColumn(Invite::getNombrePersonnes).setHeader("Nb personnes").setWidth("130px").setFlexGrow(0);
        grid.addColumn(Invite::getNumeroTable).setHeader("Table n°").setWidth("100px").setFlexGrow(0);

        grid.addComponentColumn(i -> {
            Button editBtn = new Button(VaadinIcon.EDIT.create(), e -> openDialog(i));
            editBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
            editBtn.setAriaLabel("Modifier " + i.getNomInvite());

            Button deleteBtn = new Button(VaadinIcon.TRASH.create(), e -> deleteInvite(i.getId()));
            deleteBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
            deleteBtn.setAriaLabel("Supprimer " + i.getNomInvite());

            HorizontalLayout actions = new HorizontalLayout(editBtn, deleteBtn);
            actions.setSpacing(true);
            return actions;
        }).setHeader("Actions").setWidth("160px").setFlexGrow(0);

        grid.setHeight("500px");
    }

    private void configureSearch() {
        searchField.setPlaceholder("Rechercher par nom...");
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setClearButtonVisible(true);
        searchField.setWidth("300px");
        searchField.addValueChangeListener(e -> {
            String value = e.getValue();
            if (value == null || value.trim().isEmpty()) {
                refreshGrid();
            } else {
                grid.setItems(inviteService.searchByNom(value.trim()));
            }
        });
    }

    private HorizontalLayout createToolbar() {
        Button addBtn = new Button("Ajouter invité", VaadinIcon.PLUS.create(), e -> openDialog(null));
        addBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout toolbar = new HorizontalLayout(addBtn);
        toolbar.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.END);
        toolbar.setWidthFull();
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        return toolbar;
    }

    private void openDialog(Invite invite) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(invite == null ? "Nouvel Invité" : "Modifier l'Invité");
        dialog.setWidth("500px");
        dialog.setModal(true);
        dialog.setDraggable(true);

        TextField nomField = new TextField("Nom de l'invité *");
        nomField.setWidthFull();
        nomField.setRequired(true);
        nomField.setMaxLength(100);

        IntegerField nbPersonnesField = new IntegerField("Nombre de personnes *");
        nbPersonnesField.setWidthFull();
        nbPersonnesField.setRequired(true);
        nbPersonnesField.setMin(1);
        nbPersonnesField.setStep(1);
        nbPersonnesField.setValue(1);

        IntegerField tableField = new IntegerField("Numéro de table *");
        tableField.setWidthFull();
        tableField.setRequired(true);
        tableField.setMin(1);
        tableField.setStep(1);
        if (invite == null) {
            tableField.setValue(inviteService.getNextNumeroTable());
        }

        if (invite != null) {
            nomField.setValue(invite.getNomInvite());
            nbPersonnesField.setValue(invite.getNombrePersonnes());
            tableField.setValue(invite.getNumeroTable());
        }

        VerticalLayout formLayout = new VerticalLayout(nomField, nbPersonnesField, tableField);
        formLayout.setSpacing(true);
        formLayout.setPadding(true);
        formLayout.setWidthFull();

        Button saveBtn = new Button("Enregistrer", VaadinIcon.CHECK.create(), e -> {
            try {
                String nom = nomField.getValue().trim();
                Integer nbPersonnes = nbPersonnesField.getValue();
                Integer table = tableField.getValue();

                if (nom.isEmpty()) {
                    showError("Le nom est obligatoire");
                    return;
                }
                if (nbPersonnes == null || nbPersonnes < 1) {
                    showError("Le nombre de personnes doit être au moins 1");
                    return;
                }
                if (table == null || table < 1) {
                    showError("Le numéro de table doit être au moins 1");
                    return;
                }

                Invite toSave = invite != null ? invite : new Invite();
                toSave.setNomInvite(nom);
                toSave.setNombrePersonnes(nbPersonnes);
                toSave.setNumeroTable(table);

                if (invite == null) {
                    inviteService.createInvite(toSave);
                    showSuccess("Invité ajouté");
                } else {
                    inviteService.updateInvite(invite.getId(), toSave);
                    showSuccess("Invité modifié");
                }
                dialog.close();
                refreshGrid();
            } catch (Exception ex) {
                showError("Erreur : " + ex.getMessage());
            }
        });
        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelBtn = new Button("Annuler", VaadinIcon.CLOSE.create(), e -> dialog.close());
        cancelBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        HorizontalLayout buttons = new HorizontalLayout(saveBtn, cancelBtn);
        buttons.setSpacing(true);
        buttons.setJustifyContentMode(FlexComponent.JustifyContentMode.END);

        VerticalLayout dialogLayout = new VerticalLayout(formLayout, buttons);
        dialogLayout.setPadding(true);
        dialogLayout.setSpacing(true);
        dialog.add(dialogLayout);
        dialog.open();
    }

    private void deleteInvite(Long id) {
        Dialog confirmDialog = new Dialog();
        confirmDialog.setHeaderTitle("Confirmer la suppression");

        Span message = new Span("Êtes-vous sûr de vouloir supprimer cet invité ?");
        message.addClassNames(LumoUtility.Padding.MEDIUM);

        Button confirmBtn = new Button("Supprimer", e -> {
            try {
                inviteService.deleteInvite(id);
                showSuccess("Invité supprimé");
                confirmDialog.close();
                refreshGrid();
            } catch (Exception ex) {
                showError("Erreur : " + ex.getMessage());
            }
        });
        confirmBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);

        Button cancelBtn = new Button("Annuler", e -> confirmDialog.close());
        cancelBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        HorizontalLayout buttons = new HorizontalLayout(confirmBtn, cancelBtn);
        buttons.setSpacing(true);
        buttons.setJustifyContentMode(FlexComponent.JustifyContentMode.END);

        VerticalLayout layout = new VerticalLayout(message, buttons);
        layout.setPadding(true);
        layout.setSpacing(true);
        confirmDialog.add(layout);
        confirmDialog.open();
    }

    private void refreshGrid() {
        searchField.clear();
        grid.setItems(inviteService.getAllInvites());
    }

    private void showSuccess(String msg) {
        Notification.show(msg, 3000, Notification.Position.TOP_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private void showError(String msg) {
        Notification.show(msg, 5000, Notification.Position.TOP_CENTER)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
}