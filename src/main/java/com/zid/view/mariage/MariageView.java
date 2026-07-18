package com.zid.view.mariage;

import com.zid.entity.Mariage;
import com.zid.service.MariageService;
import com.zid.view.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.datepicker.DatePicker;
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
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Vue pour la gestion du mariage (CRUD).
 */
@Route(value = "mariage", layout = MainLayout.class)
@PageTitle("Gestion du Mariage")
public class MariageView extends VerticalLayout {

    private final MariageService mariageService;
    private final Grid<Mariage> grid = new Grid<>(Mariage.class, false);
    private final Binder<Mariage> binder = new Binder<>(Mariage.class);
    private Mariage editingMariage;

    public MariageView(MariageService mariageService) {
        this.mariageService = mariageService;
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        addClassNames(LumoUtility.Padding.MEDIUM);

        configureGrid();
        configureBinder();

        HorizontalLayout toolbar = createToolbar();
        add(new H2("💍 Gestion du Mariage"), toolbar, grid);

        refreshGrid();
    }

    private void configureGrid() {
        grid.addColumn(Mariage::getNomMari).setHeader("Marié").setAutoWidth(true).setFlexGrow(1);
        grid.addColumn(Mariage::getNomMariee).setHeader("Mariée").setAutoWidth(true).setFlexGrow(1);
        grid.addColumn(m -> m.getDateMariage() != null ? m.getDateMariage().toString() : "-")
                .setHeader("Date").setAutoWidth(true);
        grid.addColumn(Mariage::getLieuMariage).setHeader("Lieu").setAutoWidth(true).setFlexGrow(2);

        grid.addComponentColumn(m -> {
            Button editBtn = new Button(VaadinIcon.EDIT.create(), e -> openDialog(m));
            editBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
            editBtn.setAriaLabel("Modifier " + m.getNomMari() + " & " + m.getNomMariee());

            Button deleteBtn = new Button(VaadinIcon.TRASH.create(), e -> deleteMariage(m.getId()));
            deleteBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
            deleteBtn.setAriaLabel("Supprimer " + m.getNomMari() + " & " + m.getNomMariee());

            HorizontalLayout actions = new HorizontalLayout(editBtn, deleteBtn);
            actions.setSpacing(true);
            return actions;
        }).setHeader("Actions").setWidth("180px").setFlexGrow(0);

        grid.setHeight("500px");
    }

    private void configureBinder() {
        binder.forField(new TextField())
                .asRequired("Le nom du marié est obligatoire")
                .withValidator(name -> name != null && name.length() <= 100, "Max 100 caractères")
                .bind(Mariage::getNomMari, Mariage::setNomMari);

        binder.forField(new TextField())
                .asRequired("Le nom de la mariée est obligatoire")
                .withValidator(name -> name != null && name.length() <= 100, "Max 100 caractères")
                .bind(Mariage::getNomMariee, Mariage::setNomMariee);

        binder.forField(new DatePicker())
                .asRequired("La date est obligatoire")
                .bind(Mariage::getDateMariage, Mariage::setDateMariage);

        binder.forField(new TextField())
                .asRequired("Le lieu est obligatoire")
                .withValidator(lieu -> lieu != null && lieu.length() <= 255, "Max 255 caractères")
                .bind(Mariage::getLieuMariage, Mariage::setLieuMariage);
    }

    private HorizontalLayout createToolbar() {
        Button addBtn = new Button("Ajouter", VaadinIcon.PLUS.create(), e -> openDialog(null));
        addBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout toolbar = new HorizontalLayout(addBtn);
        toolbar.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.END);
        toolbar.setWidthFull();
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        return toolbar;
    }

    private void openDialog(Mariage mariage) {
        editingMariage = mariage;
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(mariage == null ? "Nouveau Mariage" : "Modifier le Mariage");
        dialog.setWidth("500px");
        dialog.setModal(true);
        dialog.setDraggable(true);

        TextField nomMariField = new TextField("Nom du marié *");
        nomMariField.setWidthFull();
        nomMariField.setRequired(true);
        nomMariField.setMaxLength(100);

        TextField nomMarieeField = new TextField("Nom de la mariée *");
        nomMarieeField.setWidthFull();
        nomMarieeField.setRequired(true);
        nomMarieeField.setMaxLength(100);

        DatePicker dateField = new DatePicker("Date du mariage *");
        dateField.setWidthFull();
        dateField.setRequired(true);

        TextField lieuField = new TextField("Lieu du mariage *");
        lieuField.setWidthFull();
        lieuField.setRequired(true);
        lieuField.setMaxLength(255);

        // Bind fields manually
        if (mariage != null) {
            nomMariField.setValue(mariage.getNomMari());
            nomMarieeField.setValue(mariage.getNomMariee());
            dateField.setValue(mariage.getDateMariage());
            lieuField.setValue(mariage.getLieuMariage());
        }

        VerticalLayout formLayout = new VerticalLayout(nomMariField, nomMarieeField, dateField, lieuField);
        formLayout.setSpacing(true);
        formLayout.setPadding(true);
        formLayout.setWidthFull();

        Button saveBtn = new Button("Enregistrer", VaadinIcon.CHECK.create(), e -> {
            try {
                Mariage toSave = mariage != null ? mariage : new Mariage();
                toSave.setNomMari(nomMariField.getValue());
                toSave.setNomMariee(nomMarieeField.getValue());
                toSave.setDateMariage(dateField.getValue());
                toSave.setLieuMariage(lieuField.getValue());

                mariageService.saveMariage(toSave);
                Notification.show(mariage == null ? "Mariage créé avec succès" : "Mariage modifié avec succès",
                        3000, Notification.Position.TOP_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                dialog.close();
                refreshGrid();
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

    private void deleteMariage(Long id) {
        Dialog confirmDialog = new Dialog();
        confirmDialog.setHeaderTitle("Confirmer la suppression");

        Span message = new Span("Êtes-vous sûr de vouloir supprimer ce mariage ?");
        message.addClassNames(LumoUtility.Padding.MEDIUM);

        Button confirmBtn = new Button("Supprimer", e -> {
            try {
                mariageService.deleteMariage(id);
                Notification.show("Mariage supprimé", 3000, Notification.Position.TOP_CENTER)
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
        grid.setItems(mariageService.getAllMariages());
    }
}