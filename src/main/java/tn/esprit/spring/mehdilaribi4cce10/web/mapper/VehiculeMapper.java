package tn.esprit.spring.mehdilaribi4cce10.web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import tn.esprit.spring.mehdilaribi4cce10.domain.Agence;
import tn.esprit.spring.mehdilaribi4cce10.domain.Equipement;
import tn.esprit.spring.mehdilaribi4cce10.domain.Vehicule;
import tn.esprit.spring.mehdilaribi4cce10.web.dto.VehiculeDTO;
import tn.esprit.spring.mehdilaribi4cce10.web.dto.VehiculeRequestDTO;
import tn.esprit.spring.mehdilaribi4cce10.web.dto.VehiculeResponseDTO;
import tn.esprit.spring.mehdilaribi4cce10.web.dto.VehiculeResumeDTO;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface VehiculeMapper {

    // 1. Entité -> DTO détaillé
    @Mapping(source = "idVehicule", target = "id")
    @Mapping(source = "agence.nom", target = "agenceNom")
    @Mapping(source = "equipements", target = "equipementLibelles")
    VehiculeResponseDTO toDto(Vehicule vehicule);

    // 2. Entité -> DTO résumé
    @Mapping(source = "idVehicule", target = "id")
    VehiculeResumeDTO toResumeDto(Vehicule vehicule);

    List<VehiculeResumeDTO> toResumeDtoList(List<Vehicule> vehicules);

    // 3. DTO requête -> Entité
    @Mapping(target = "idVehicule", ignore = true)
    @Mapping(target = "statut", constant = "DISPONIBLE")
    @Mapping(target = "agence", ignore = true)
    @Mapping(target = "equipements", ignore = true)
    @Mapping(target = "reservations", ignore = true)
    @Mapping(target = "maintenances", ignore = true)
    Vehicule toEntity(VehiculeRequestDTO dto);

    // 4. Conversion d'un élément de la collection d'équipements
    default String toLibelle(Equipement equipement) {
        return equipement != null ? equipement.getLibelle() : null;
    }

    // --- Méthodes héritées de l'Atelier 8 (update / affectations) ---
    @Mapping(source = "agence.idAgence", target = "agenceId")
    @Mapping(target = "equipementIds", expression = "java(mapEquipementsToIds(vehicule.getEquipements()))")
    VehiculeDTO toLegacyDto(Vehicule vehicule);

    @Mapping(target = "agence", expression = "java(mapAgenceIdToAgence(dto.getAgenceId()))")
    @Mapping(target = "equipements", ignore = true)
    @Mapping(target = "maintenances", ignore = true)
    @Mapping(target = "reservations", ignore = true)
    Vehicule toLegacyEntity(VehiculeDTO dto);

    @Mapping(target = "idVehicule", ignore = true)
    @Mapping(target = "agence", expression = "java(mapAgenceIdToAgence(dto.getAgenceId()))")
    @Mapping(target = "equipements", ignore = true)
    @Mapping(target = "maintenances", ignore = true)
    @Mapping(target = "reservations", ignore = true)
    void updateEntityFromDto(VehiculeDTO dto, @MappingTarget Vehicule vehicule);

    default Agence mapAgenceIdToAgence(Long agenceId) {
        if (agenceId == null) {
            return null;
        }
        Agence agence = new Agence();
        agence.setIdAgence(agenceId);
        return agence;
    }

    default Set<Long> mapEquipementsToIds(Set<Equipement> equipements) {
        if (equipements == null || equipements.isEmpty()) {
            return Collections.emptySet();
        }
        return equipements.stream()
                .map(Equipement::getIdEquipement)
                .collect(Collectors.toSet());
    }
}
