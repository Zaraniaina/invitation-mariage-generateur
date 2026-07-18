package com.zid.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * Entité représentant un invité au mariage.
 */
@Entity
@Table(name = "invite")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Invite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom de l'invité est obligatoire")
    @Size(max = 100, message = "Le nom de l'invité ne doit pas dépasser 100 caractères")
    @Column(name = "nom_invite", nullable = false, length = 100)
    private String nomInvite;

    @NotNull(message = "Le nombre de personnes est obligatoire")
    @Min(value = 1, message = "Le nombre de personnes doit être au moins 1")
    @Column(name = "nombre_personnes", nullable = false)
    private Integer nombrePersonnes;

    @NotNull(message = "Le numéro de table est obligatoire")
    @Min(value = 1, message = "Le numéro de table doit être au moins 1")
    @Column(name = "numero_table", nullable = false)
    private Integer numeroTable;
}