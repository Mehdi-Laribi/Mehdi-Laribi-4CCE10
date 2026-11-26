package tn.esprit.spring.mehdilaribi4cce10.service;

import tn.esprit.spring.mehdilaribi4cce10.web.dto.VehiculeDTO;

import java.util.List;

public interface IVehiculeService {

    VehiculeDTO create(VehiculeDTO dto);

    VehiculeDTO findById(Long id);

    List<VehiculeDTO> findAll();

    VehiculeDTO update(Long id, VehiculeDTO dto);

    void deleteById(Long id);

    VehiculeDTO assignAgence(Long idVehicule, Long idAgence);

    VehiculeDTO assignEquipement(Long idVehicule, Long idEquipement);

    void unassignEquipement(Long idVehicule, Long idEquipement);

    VehiculeDTO addAndAssignAgence(VehiculeDTO dto, Long idAgence);
}