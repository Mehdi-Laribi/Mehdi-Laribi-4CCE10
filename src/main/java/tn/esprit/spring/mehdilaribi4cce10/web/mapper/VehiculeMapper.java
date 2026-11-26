package tn.esprit.spring.mehdilaribi4cce10.web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import tn.esprit.spring.mehdilaribi4cce10.domain.Agence;
import tn.esprit.spring.mehdilaribi4cce10.domain.Equipement;
import tn.esprit.spring.mehdilaribi4cce10.domain.Vehicule;
import tn.esprit.spring.mehdilaribi4cce10.web.dto.VehiculeDTO;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface VehiculeMapper {

    @Mapping(source = "agence.idAgence", target = "agenceId")
    @Mapping(target = "equipementIds", expression = "java(mapEquipementsToIds(vehicule.getEquipements()))")
    VehiculeDTO toDto(Vehicule vehicule);

    List<VehiculeDTO> toDtoList(List<Vehicule> vehicules);

    @Mapping(target = "agence", expression = "java(mapAgenceIdToAgence(dto.getAgenceId()))")
    @Mapping(target = "equipements", ignore = true)
    @Mapping(target = "maintenances", ignore = true)
    @Mapping(target = "reservations", ignore = true)
    Vehicule toEntity(VehiculeDTO dto);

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