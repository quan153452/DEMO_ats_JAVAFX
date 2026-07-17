package org.ats.services;

import org.ats.dto.SkillResponse;
import java.util.List;

public interface SkillService {
    List<SkillResponse> findAll();
    void save(String skillName); // Thêm mới
    void update(Long id, String skillName); // Cập nhật
    void delete(Long id); // Xóa
}