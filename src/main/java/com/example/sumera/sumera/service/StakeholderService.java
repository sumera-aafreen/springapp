package com.example.sumera.sumera.service;

import com.example.sumera.sumera.dto.StakeholderDTO;
import com.example.sumera.sumera.entity.Idea;
import com.example.sumera.sumera.entity.Stakeholder;
import com.example.sumera.sumera.entity.User;
import com.example.sumera.sumera.repository.StakeholderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StakeholderService {

    private final StakeholderRepository stakeholderRepository;
    private final IdeaService ideaService;

    public Stakeholder createInvestorInterest(Long ideaId, User investor, String contactInfo, String message) {
        Stakeholder s = new Stakeholder();
        s.setUser(investor);
        s.setStakeholderType(Stakeholder.StakeholderType.INVESTOR);
        s.setContactInfo(contactInfo);
        s.setInteractionHistory(message);
        s.setRelationship("idea:" + ideaId);
        // engagement level default
        s.setEngagementLevel(0);
        return stakeholderRepository.save(s);
    }

    public List<Stakeholder> findByInvestorUserId(Long userId) {
        return stakeholderRepository.findByUserUserId(userId);
    }

    public List<Stakeholder> findInterestsReceivedForOwner(Long ownerUserId) {
        List<Stakeholder> all = stakeholderRepository.findAll();
        List<Stakeholder> result = new ArrayList<>();
        for (Stakeholder s : all) {
            String rel = s.getRelationship();
            if (rel != null && rel.startsWith("idea:")) {
                try {
                    Long ideaId = Long.parseLong(rel.substring("idea:".length()));
                    Optional<Idea> ideaOpt = ideaService.getIdeaById(ideaId);
                    if (ideaOpt.isPresent() && ideaOpt.get().getOwner() != null
                            && ideaOpt.get().getOwner().getUserId().equals(ownerUserId)) {
                        result.add(s);
                    }
                } catch (NumberFormatException ex) {
                    // skip malformed relationship
                }
            }
        }
        return result;
    }

    public List<StakeholderDTO> toDtoList(List<Stakeholder> list) {
        List<StakeholderDTO> out = new ArrayList<>();
        for (Stakeholder s : list) {
            out.add(toDto(s));
        }
        return out;
    }

    public StakeholderDTO toDto(Stakeholder s) {
        StakeholderDTO dto = new StakeholderDTO();
        dto.setStakeholderId(s.getStakeholderId());
        if (s.getUser() != null) {
            dto.setUserId(s.getUser().getUserId());
            dto.setUsername(s.getUser().getUsername());
            dto.setEmail(s.getUser().getEmail());
        }
        dto.setContactInfo(s.getContactInfo());
        dto.setMessage(s.getInteractionHistory());
        dto.setRelationship(s.getRelationship());
        dto.setEngagementLevel(s.getEngagementLevel());
        dto.setCreatedAt(LocalDateTime.now());
        // parse ideaId from relationship if present
        if (s.getRelationship() != null && s.getRelationship().startsWith("idea:")) {
            try {
                dto.setIdeaId(Long.parseLong(s.getRelationship().substring("idea:".length())));
            } catch (NumberFormatException ex) {
                // ignore
            }
        }
        return dto;
    }

    public List<Stakeholder> findByIdeaId(Long ideaId) {
        List<Stakeholder> all = stakeholderRepository.findAll();
        List<Stakeholder> out = new ArrayList<>();
        for (Stakeholder s : all) {
            String rel = s.getRelationship();
            if (rel != null && rel.startsWith("idea:")) {
                try {
                    Long id = Long.parseLong(rel.substring("idea:".length()));
                    if (id.equals(ideaId))
                        out.add(s);
                } catch (NumberFormatException ex) {
                    // ignore
                }
            }
        }
        return out;
    }
}
