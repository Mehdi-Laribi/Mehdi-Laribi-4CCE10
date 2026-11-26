package tn.esprit.spring.mehdilaribi4cce10.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.spring.mehdilaribi4cce10.domain.Agence;
import tn.esprit.spring.mehdilaribi4cce10.domain.CategorieVehicule;
import tn.esprit.spring.mehdilaribi4cce10.domain.Equipement;
import tn.esprit.spring.mehdilaribi4cce10.domain.StatutVehicule;
import tn.esprit.spring.mehdilaribi4cce10.domain.Vehicule;
import tn.esprit.spring.mehdilaribi4cce10.exception.ResourceNotFoundException;
import tn.esprit.spring.mehdilaribi4cce10.repository.IAgenceRepository;
import tn.esprit.spring.mehdilaribi4cce10.repository.IEquipementRepository;
import tn.esprit.spring.mehdilaribi4cce10.repository.IVehiculeRepository;
import tn.esprit.spring.mehdilaribi4cce10.web.dto.VehiculeDTO;
import tn.esprit.spring.mehdilaribi4cce10.web.dto.VehiculeRequestDTO;
import tn.esprit.spring.mehdilaribi4cce10.web.dto.VehiculeResponseDTO;
import tn.esprit.spring.mehdilaribi4cce10.web.dto.VehiculeResumeDTO;
import tn.esprit.spring.mehdilaribi4cce10.web.mapper.VehiculeMapper;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VehiculeServiceImpl implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;
    private final IAgenceRepository agenceRepository;
    private final IEquipementRepository equipementRepository;
    private final VehiculeMapper vehiculeMapper;

    @Override
    @Transactional
    public VehiculeResponseDTO create(VehiculeRequestDTO dto) {
        if (vehiculeRepository.existsByImmatriculation(dto.immatriculation())) {
            throw new IllegalArgumentException("L'immatriculation " + dto.immatriculation() + " est déjà utilisée");
        }

        Vehicule entity = vehiculeMapper.toEntity(dto);
        Agence agence = agenceRepository.findById(dto.agenceId())
                .orElseThrow(() -> new ResourceNotFoundException("Agence", dto.agenceId()));
        entity.setAgence(agence);

        return vehiculeMapper.toDto(vehiculeRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public VehiculeResponseDTO findById(Long id) {
        return vehiculeMapper.toDto(getVehiculeEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findAll() {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findAll());
    }

    @Override
    @Transactional
    public VehiculeDTO update(Long id, VehiculeDTO dto) {
        verifierTarif(dto);
        Vehicule existant = getVehiculeEntity(id);
        vehiculeMapper.updateEntityFromDto(dto, existant);
        if (dto.getAgenceId() != null) {
            Agence agence = agenceRepository.findById(dto.getAgenceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Agence", dto.getAgenceId()));
            existant.setAgence(agence);
        }
        return vehiculeMapper.toLegacyDto(vehiculeRepository.save(existant));
    }

    @Override
    public void deleteById(Long id) {
        if (!vehiculeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vehicule", id);
        }
        vehiculeRepository.deleteById(id);
    }

    @Override
    @Transactional
    public VehiculeDTO assignAgence(Long idVehicule, Long idAgence) {
        Vehicule vehicule = getVehiculeEntity(idVehicule);
        Agence agence = agenceRepository.findById(idAgence)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", idAgence));
        vehicule.setAgence(agence);
        return vehiculeMapper.toLegacyDto(vehiculeRepository.save(vehicule));
    }

    @Override
    @Transactional
    public VehiculeDTO assignEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = getVehiculeEntity(idVehicule);
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", idEquipement));
        vehicule.getEquipements().add(equipement);
        return vehiculeMapper.toLegacyDto(vehiculeRepository.save(vehicule));
    }

    @Override
    @Transactional
    public void unassignEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = getVehiculeEntity(idVehicule);
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", idEquipement));
        vehicule.getEquipements().remove(equipement);
        vehiculeRepository.save(vehicule);
    }

    @Override
    @Transactional
    public VehiculeDTO addAndAssignAgence(VehiculeDTO dto, Long idAgence) {
        if (dto.getIdVehicule() != null) {
            throw new IllegalArgumentException("L'identifiant doit être null pour la création");
        }
        verifierTarif(dto);
        if (dto.getImmatriculation() != null && vehiculeRepository.existsByImmatriculation(dto.getImmatriculation())) {
            throw new IllegalArgumentException("L'immatriculation " + dto.getImmatriculation() + " est déjà utilisée");
        }

        Agence agence = agenceRepository.findById(idAgence)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", idAgence));
        Vehicule entity = vehiculeMapper.toLegacyEntity(dto);
        if (entity.getStatut() == null) {
            entity.setStatut(StatutVehicule.DISPONIBLE);
        }
        entity.setAgence(agence);
        return vehiculeMapper.toLegacyDto(vehiculeRepository.save(entity));
    }

    // --- Étape 6 : Méthodes avec Keywords (K1 à K10) ---

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByMarque(String marque) {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findByMarque(marque));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByCategorieAndStatut(CategorieVehicule categorie, StatutVehicule statut) {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findByCategorieAndStatut(categorie, statut));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByTarifBetween(BigDecimal min, BigDecimal max) {
        return vehiculeMapper.toResumeDtoList(
                vehiculeRepository.findByTarifJournalierBetweenOrderByTarifJournalierAsc(min, max)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByModeleContenant(String motCle) {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findByModeleContainingIgnoreCase(motCle));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByCategories(List<CategorieVehicule> categories) {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findByCategorieIn(categories));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByImmatriculation(String immatriculation) {
        return vehiculeRepository.existsByImmatriculation(immatriculation);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByStatut(StatutVehicule statut) {
        return vehiculeRepository.countByStatut(statut);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findTop3MoinsChers() {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findTop3ByOrderByTarifJournalierAsc());
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByAgence(Long agenceId) {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findByAgence_IdAgence(agenceId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findSansAgence() {
        return vehiculeMapper.toResumeDtoList(vehiculeRepository.findByAgenceIsNull());
    }

    private Vehicule getVehiculeEntity(Long id) {
        return vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", id));
    }

    private void verifierTarif(VehiculeDTO dto) {
        if (dto.getTarifJournalier() != null && dto.getTarifJournalier().signum() < 0) {
            throw new IllegalArgumentException("Le tarif journalier ne peut pas être négatif");
        }
    }
}