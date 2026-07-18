package com.zid.view.programme;

import com.zid.entity.Programme;
import com.zid.service.ProgrammeService;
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
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.timepicker.TimePicker;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;

import java.time.LocalTime;

/**
 * Vue pour la gestion du programme du mariage (CRUD + Monter/Descendre).
 */
@Route(value = "programme", layout = MainLayout.class)
@PageTitle("Gestion du Programme")
public class ProgrammeView extends VerticalLayout {

    private final ProgrammeService programmeService;
    private final Grid<Programme> grid = new Grid<>(Programme.class, false);
    private Programme editingProgramme;

    public ProgrammeView(ProgrammeService programmeService) {
        this.programmeService = programmeService;
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassNames(LumoUtility.Padding.MEDIUM);

        configureGrid();

        HorizontalLayout toolbar = createToolbar();
        add(new H2("📅 Gestion du Programme"), toolbar, grid);

        refreshGrid();
    }

    private void configureGrid() {
        grid.addColumn(Programme::getOrdre).setHeader("Ordre").setWidth("80px").setFlexGrow(0);
        grid.addColumn(p -> p.getHeure() != null ? p.getHeure().toString() : "-").setHeader("Heure").setWidth("120px")
                .setFlexGrow(0);
        grid.addColumn(Programme::getActivite).setHeader("Activité").setAutoWidth(true).setFlexGrow(1);
        grid.addColumn(Programme::getDescription).setHeader("Description").setAutoWidth(true).setFlexGrow(2);

        grid.addComponentColumn(p -> {
            Button upBtn = new Button(VaadinIcon.ARROW_UP.create(), e -> moveUp(p.getId()));
            upBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
            upBtn.setAriaLabel("Monter " + p.getActivite());

            Button downBtn = new Button(VaadinIcon.ARROW_DOWN.create(), e -> moveDown(p.getId()));
            downBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
            downBtn.setAriaLabel("Descendre " + p.getActivite());

            Button editBtn = new Button(VaadinIcon.EDIT.create(), e -> openDialog(p));
            editBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
            editBtn.setAriaLabel("Modifier " + p.getActivite());

            Button deleteBtn = new Button(VaadinIcon.TRASH.create(), e -> deleteProgramme(p.getId()));
            deleteBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
            deleteBtn.setAriaLabel("Supprimer " + p.getActivite());

            HorizontalLayout actions = new HorizontalLayout(upBtn, downBtn, editBtn, deleteBtn);
            actions.setSpacing(true);
            return actions;
        }).setHeader("Actions").setWidth("280px").setFlexGrow(0);

        grid.setHeight("500px");
    }

    private HorizontalLayout createToolbar() {
        Button addBtn = new Button("Ajouter activité", VaadinIcon.PLUS.create(), e -> openDialog(null));
        addBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button reorderBtn = new Button("Réordonner (1, 2, 3...)", VaadinIcon.SORT.create(), e -> {
            programmeService.reordonnerSequentiel();
            Notification.show("Programme réordonné", 3000, Notification.Position.TOP_CENTER)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            refreshGrid();
        });
        reorderBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        HorizontalLayout toolbar = new HorizontalLayout(addBtn, reorderBtn);
        toolbar.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.END);
        toolbar.setWidthFull();
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        toolbar.setSpacing(true);
        return toolbar;
    }

    private void openDialog(Programme programme) {
        editingProgramme = programme;
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(programme == null ? "Nouvelle Activité" : "Modifier l'Activité");
        dialog.setWidth("500px");
        dialog.setModal(true);
        dialog.setDraggable(true);

        TextField ordreField = new TextField("Ordre *");
        ordreField.setWidthFull();
        ordreField.setRequired(true);
        ordreField.setHelperText("Numéro d'ordre (ex: 1, 2, 3...)");

        TimePicker heureField = new TimePicker("Heure *");
        heureField.setWidthFull();
        heureField.setRequired(true);
        heureField.setStep(java.time.Duration.ofMinutes(5));

        TextField activiteField = new TextField("Activité *");
        activiteField.setWidthFull();
        activiteField.setRequired(true);
        activiteField.setMaxLength(100);

        TextField descriptionField = new TextField("Description");
        descriptionField.setWidthFull();
        descriptionField.setMaxLength(500);

        if (programme != null) {
            ordreField.setValue(String.valueOf(programme.getOrdre()));
            heureField.setValue(programme.getHeure());
            activiteField.setValue(programme.getActivite());
            descriptionField.setValue(programme.getDescription());
        } else {
            // Pré-remplir l'ordre avec le suivant
            ordreField.setValue(String.valueOf(programmeService.getNextOrdre()));
        }

        VerticalLayout formLayout = new VerticalLayout(ordreField, heureField, activiteField, descriptionField);
        formLayout.setSpacing(true);
        formLayout.setPadding(true);
        formLayout.setWidthFull();

        Button saveBtn = new Button("Enregistrer", VaadinIcon.CHECK.create(), e -> {
            try {
                int ordre = Integer.parseInt(ordreField.getValue().trim());
                LocalTime heure = heureField.getValue();
                String activite = activiteField.getValue().trim();
                String description = descriptionField.getValue() != null ? descriptionField.getValue().trim() : "";

                if (activite.isEmpty()) {
                    Notification.show("L'activité est obligatoire", 3000, Notification.Position.TOP_CENTER)
                            .addThemeVariants(NotificationVariant.LUMO_ERROR);
                    return;
                }

                Programme toSave = programme != null ? programme : new Programme();
                toSave.setOrdre(ordre);
                toSave.setHeure(heure);
                toSave.setActivite(activite);
                toSave.setDescription(description);

                if (programme == null) {
                    programmeService.createProgramme(toSave);
                    Notification.show("Activité ajoutée", 3000, Notification.Position.TOP_CENTER)
                            .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                } else {
                    programmeService.updateProgramme(programme.getId(), toSave);
                    Notification.show("Activité modifiée", 3000, Notification.Position.TOP_CENTER)
                            .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                }
                dialog.close();
                refreshGrid();
            } catch (NumberFormatException ex) {
                Notification.show("Ordre invalide (doit être un nombre)", 3000, Notification.Position.TOP_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            } catch (Exception ex) {
                Notification.show("Erreur : " + ex.getMessage(), 5000, Notification.Position.TOP_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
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

    private void moveUp(Long id) {
        try {
            programmeService.monterOrdre(id);
            Notification.show("Activité montée", 2000, Notification.Position.TOP_CENTER)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            refreshGrid();
        } catch (Exception ex) {
            Notification.show("Erreur : " + ex.getMessage(), 5000, Notification.Position.TOP_CENTER)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void moveDown(Long id) {
        try {
            programmeService.descendreOrdre(id);
            Notification.show("Activité descendue", 2000, Notification.Position.TOP_CENTER)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            refreshGrid();
        } catch (Exception ex) {
            Notification.show("Erreur : " + ex.getMessage(), 5000, Notification.Position.TOP_CENTER)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }

    private void deleteProgramme(Long id) {
        Dialog confirmDialog = new Dialog();
        confirmDialog.setHeaderTitle("Confirmer la suppression");

        com.vaadin.flow.component.html.Span message = new com.vaadin.flow.component.html.Span(
                "Êtes-vous sûr de vouloir supprimer cette activité ?");
        message.addClassNames(LumoUtility.Padding.MEDIUM);

        Button confirmBtn = new Button("Supprimer", e -> {
            try {
                programmeService.deleteProgramme(id);
                Notification.show("Activité supprimée", 3000, Notification.Position.TOP_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                confirmDialog.close();
                refreshGrid();
            } catch (Exception ex) {
                Notification.show("Erreur : " + ex.getMessage(), 5000, Notification.Position.TOP_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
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
        grid.setItems(programmeService.getAllProgramme());
    }
}