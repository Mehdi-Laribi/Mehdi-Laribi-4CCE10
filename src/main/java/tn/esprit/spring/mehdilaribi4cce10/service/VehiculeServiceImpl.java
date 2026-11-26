package tn.esprit.spring.mehdilaribi4cce10.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.spring.mehdilaribi4cce10.domain.Agence;
import tn.esprit.spring.mehdilaribi4cce10.domain.Equipement;
import tn.esprit.spring.mehdilaribi4cce10.domain.Vehicule;
import tn.esprit.spring.mehdilaribi4cce10.exception.ResourceNotFoundException;
import tn.esprit.spring.mehdilaribi4cce10.repository.IAgenceRepository;
import tn.esprit.spring.mehdilaribi4cce10.repository.IEquipementRepository;
import tn.esprit.spring.mehdilaribi4cce10.repository.IVehiculeRepository;
import tn.esprit.spring.mehdilaribi4cce10.web.dto.VehiculeDTO;
import tn.esprit.spring.mehdilaribi4cce10.web.mapper.VehiculeMapper;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VehiculeServiceImpl implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;
    private final IAgenceRepository agenceRepository;
    private final IEquipementRepository equipementRepository;
    private final VehiculeMapper vehiculeMapper;

    @Override
    public VehiculeDTO create(VehiculeDTO dto) {
        if (dto.getIdVehicule() != null) {
            throw new IllegalArgumentException("L'identifiant doit être null pour la création");
        }
        verifierTarif(dto);
        Vehicule entity = vehiculeMapper.toEntity(dto);
        if (dto.getAgenceId() != null) {
            Agence agence = agenceRepository.findById(dto.getAgenceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Agence", dto.getAgenceId()));
            entity.setAgence(agence);
        }
        return vehiculeMapper.toDto(vehiculeRepository.save(entity));
    }

    @Override
    public VehiculeDTO findById(Long id) {
        return vehiculeMapper.toDto(getVehiculeEntity(id));
    }

    @Override
    public List<VehiculeDTO> findAll() {
        return vehiculeRepository.findAll()
                .stream()
                .map(vehiculeMapper::toDto)
                .toList();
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
        return vehiculeMapper.toDto(vehiculeRepository.save(existant));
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
        return vehiculeMapper.toDto(vehiculeRepository.save(vehicule));
    }

    @Override
    @Transactional
    public VehiculeDTO assignEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = getVehiculeEntity(idVehicule);
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", idEquipement));
        vehicule.getEquipements().add(equipement);
        return vehiculeMapper.toDto(vehiculeRepository.save(vehicule));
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
        Agence agence = agenceRepository.findById(idAgence)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", idAgence));
        Vehicule entity = vehiculeMapper.toEntity(dto);
        entity.setAgence(agence);
        return vehiculeMapper.toDto(vehiculeRepository.save(entity));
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