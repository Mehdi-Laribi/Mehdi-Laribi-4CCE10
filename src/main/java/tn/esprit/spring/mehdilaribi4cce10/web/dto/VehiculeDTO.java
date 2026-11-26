package tn.esprit.spring.mehdilaribi4cce10.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tn.esprit.spring.mehdilaribi4cce10.domain.CategorieVehicule;
import tn.esprit.spring.mehdilaribi4cce10.domain.StatutVehicule;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VehiculeDTO {

    private Long idVehicule;

    @NotBlank(message = "L'immatriculation est obligatoire")
    @Pattern(regexp = "^[0-9]{1,3}TU[0-9]{1,4}$", message = "Format d'immatriculation invalide (ex: 120TU1001)")
    private String immatriculation;

    @NotBlank(message = "La marque est obligatoire")
    @Size(max = 30, message = "La marque ne doit pas dépasser 30 caractères")
    private String marque;

    @NotBlank(message = "Le modèle est obligatoire")
    @Size(max = 30, message = "Le modèle ne doit pas dépasser 30 caractères")
    private String modele;

    @NotNull(message = "La catégorie est obligatoire")
    private CategorieVehicule categorie;

    @NotNull(message = "Le tarif journalier est obligatoire")
    @Positive(message = "Le tarif journalier doit être strictement positif")
    private BigDecimal tarifJournalier;

    private StatutVehicule statut;

    @NotNull(message = "L'identifiant de l'agence est obligatoire")
    private Long agenceId;

    private Set<Long> equipementIds = new HashSet<>();
}