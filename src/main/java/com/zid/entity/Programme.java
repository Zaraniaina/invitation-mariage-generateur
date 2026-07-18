package com.zid.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalTime;
import lombok.*;

/**
 * Entité représentant un élément du programme du mariage.
 * Ordonné par le champ 'ordre'.
 */
@Entity
@Table(name = "programme")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Programme {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "L'heure est obligatoire")
    @Column(name = "heure", nullable = false)
    private LocalTime heure;

    @NotBlank(message = "L'activité est obligatoire")
    @Size(max = 100, message = "L'activité ne doit pas dépasser 100 caractères")
    @Column(name = "activite", nullable = false, length = 100)
    private String activite;

    @Size(max = 500, message = "La description ne doit pas dépasser 500 caractères")
    @Column(name = "description", length = 500)
    private String description;

    @NotNull(message = "L'ordre est obligatoire")
    @Column(name = "ordre", nullable = false, unique = true)
    private Integer ordre;
}