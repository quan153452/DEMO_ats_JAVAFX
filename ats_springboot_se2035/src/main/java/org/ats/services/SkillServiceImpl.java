package org.ats.services;

import lombok.RequiredArgsConstructor;
import org.ats.dao.SkillDao;
import org.ats.dto.SkillResponse;
import org.ats.entities.Skill;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SkillServiceImpl implements SkillService {

    private final SkillDao skillDao;

    @Override
    @Transactional(readOnly = true)
    public List<SkillResponse> findAll() {
        List<Skill> skills = skillDao.findAll();
        return toDto(skills);
    }

    @Override
    @Transactional
    public void save(String skillName) {
        Skill skill = Skill.builder()
                .skillName(skillName)
                .build();
        skillDao.createSkill(skill); // Gọi đúng hàm createSkill trong SkillDaoImpl
    }

    @Override
    @Transactional
    public void update(Long id, String skillName) {
        Skill skill = Skill.builder()
                .id(id)
                .skillName(skillName)
                .build();
        skillDao.updateSkill(skill); // Gọi đúng hàm updateSkill trong SkillDaoImpl
    }

    @Override
    @Transactional
    public void delete(Long id) {
        skillDao.delete(id); // Gọi đúng hàm delete(Long id) nhận tham số kiểu Long trong SkillDaoImpl
    }

    private List<SkillResponse> toDto(List<Skill> skills) {
        return skills.stream().map(skill -> SkillResponse.builder()
                .id(skill.getId())
                .skillName(skill.getSkillName())
                .build()
        ).collect(Collectors.toList());
    }
}