package com.zid.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.*;

/**
 * Entité représentant un mariage.
 * Un seul mariage sera actif dans l'application.
 */
@Entity
@Table(name = "mariage")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Mariage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom du mari est obligatoire")
    @Size(max = 100, message = "Le nom du mari ne doit pas dépasser 100 caractères")
    @Column(name = "nom_mari", nullable = false, length = 100)
    private String nomMari;

    @NotBlank(message = "Le nom de la mariée est obligatoire")
    @Size(max = 100, message = "Le nom de la mariée ne doit pas dépasser 100 caractères")
    @Column(name = "nom_mariee", nullable = false, length = 100)
    private String nomMariee;

    @NotNull(message = "La date du mariage est obligatoire")
    @Column(name = "date_mariage", nullable = false)
    private LocalDate dateMariage;

    @NotBlank(message = "Le lieu du mariage est obligatoire")
    @Size(max = 255, message = "Le lieu du mariage ne doit pas dépasser 255 caractères")
    @Column(name = "lieu_mariage", nullable = false, length = 255)
    private String lieuMariage;
}