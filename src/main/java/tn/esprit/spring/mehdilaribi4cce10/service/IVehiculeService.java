package tn.esprit.spring.mehdilaribi4cce10.service;

import tn.esprit.spring.mehdilaribi4cce10.domain.CategorieVehicule;
import tn.esprit.spring.mehdilaribi4cce10.domain.StatutVehicule;
import tn.esprit.spring.mehdilaribi4cce10.web.dto.VehiculeDTO;
import tn.esprit.spring.mehdilaribi4cce10.web.dto.VehiculeRequestDTO;
import tn.esprit.spring.mehdilaribi4cce10.web.dto.VehiculeResponseDTO;
import tn.esprit.spring.mehdilaribi4cce10.web.dto.VehiculeResumeDTO;

import java.math.BigDecimal;
import java.util.List;

public interface IVehiculeService {

    VehiculeResponseDTO create(VehiculeRequestDTO dto);

    VehiculeResponseDTO findById(Long id);

    List<VehiculeResumeDTO> findAll();

    VehiculeDTO update(Long id, VehiculeDTO dto);

    void deleteById(Long id);

    VehiculeDTO assignAgence(Long idVehicule, Long idAgence);

    VehiculeDTO assignEquipement(Long idVehicule, Long idEquipement);

    void unassignEquipement(Long idVehicule, Long idEquipement);

    VehiculeDTO addAndAssignAgence(VehiculeDTO dto, Long idAgence);

    // K1 à K10
    List<VehiculeResumeDTO> findByMarque(String marque);

    List<VehiculeResumeDTO> findByCategorieAndStatut(CategorieVehicule categorie, StatutVehicule statut);

    List<VehiculeResumeDTO> findByTarifBetween(BigDecimal min, BigDecimal max);

    List<VehiculeResumeDTO> findByModeleContenant(String motCle);

    List<VehiculeResumeDTO> findByCategories(List<CategorieVehicule> categories);

    boolean existsByImmatriculation(String immatriculation);

    long countByStatut(StatutVehicule statut);

    List<VehiculeResumeDTO> findTop3MoinsChers();

    List<VehiculeResumeDTO> findByAgence(Long agenceId);

    List<VehiculeResumeDTO> findSansAgence();
}