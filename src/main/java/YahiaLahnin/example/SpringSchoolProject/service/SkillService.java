package YahiaLahnin.example.SpringSchoolProject.service;

import YahiaLahnin.example.SpringSchoolProject.dto.SkillDTO;
import YahiaLahnin.example.SpringSchoolProject.dao.entity.Skill;
import YahiaLahnin.example.SpringSchoolProject.dao.repository.SkillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SkillService {
    
    private final SkillRepository skillRepository;
    
    public List<SkillDTO> getAllSkills() {
        return skillRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public SkillDTO getSkillById(Long id) {
        Skill skill = skillRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Skill not found"));
        return toDTO(skill);
    }
    
    @Transactional
    public SkillDTO createSkill(SkillDTO dto) {
        Skill skill = new Skill();
        skill.setName(dto.getName());
        skill.setCategory(dto.getCategory());
        skill = skillRepository.save(skill);
        return toDTO(skill);
    }
    
    @Transactional
    public SkillDTO updateSkill(Long id, SkillDTO dto) {
        Skill skill = skillRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Skill not found"));
        skill.setName(dto.getName());
        skill.setCategory(dto.getCategory());
        skill = skillRepository.save(skill);
        return toDTO(skill);
    }
    
    @Transactional
    public void deleteSkill(Long id) {
        skillRepository.deleteById(id);
    }
    
    private SkillDTO toDTO(Skill skill) {
        return new SkillDTO(skill.getId(), skill.getName(), skill.getCategory());
    }
}
