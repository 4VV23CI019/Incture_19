package com.erasm.service;

import com.erasm.entity.Skill;

import java.util.List;

public interface SkillService {
    Skill add(String name);
    Skill update(Long id, String name);
    void delete(Long id);
    List<Skill> getAll();
}
