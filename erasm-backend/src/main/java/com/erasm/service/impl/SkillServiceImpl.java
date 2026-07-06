package com.erasm.service.impl;

import com.erasm.entity.Skill;
import com.erasm.exception.DuplicateResourceException;
import com.erasm.exception.SkillNotFoundException;
import com.erasm.repository.SkillRepository;
import com.erasm.service.SkillService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SkillServiceImpl implements SkillService {

    private final SkillRepository skillRepository;

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public Skill add(String name) {
        if (skillRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Skill already exists: " + name);
        }
        return skillRepository.save(Skill.builder().name(name).build());
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public Skill update(Long id, String name) {
        Skill skill = skillRepository.findById(id)
                .orElseThrow(() -> new SkillNotFoundException("Skill not found: " + id));
        skill.setName(name);
        return skillRepository.save(skill);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(Long id) {
        Skill skill = skillRepository.findById(id)
                .orElseThrow(() -> new SkillNotFoundException("Skill not found: " + id));
        skillRepository.delete(skill);
    }

    @Override
    public List<Skill> getAll() {
        return skillRepository.findAll();
    }
}
