package org.ats.dao;

import jakarta.persistence.TypedQuery;
import lombok.RequiredArgsConstructor;
import org.ats.entities.Skill;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class SkillDaoImpl implements SkillDao {
    private final SessionFactory sessionFactory;

    @Override
    public Skill createSkill(Skill skill) {
        Session session = sessionFactory.openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.persist(skill);
            tx.commit(); // Ép commit để lưu dữ liệu xuống DB ngay lập tức
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        } finally {
            session.close(); // Đóng session để dọn dẹp bộ nhớ đệm (Cache)
        }
        return skill;
    }

    @Override
    public void delete(Long id) {
        Session session = sessionFactory.openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            Skill skill = session.get(Skill.class, id);
            if (skill != null) {
                session.remove(skill);
            }
            tx.commit(); // Ép commit để cập nhật thay đổi xóa xuống DB
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        } finally {
            session.close();
        }
    }

    @Override
    public Skill updateSkill(Skill skill) {
        Session session = sessionFactory.openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            session.merge(skill);
            tx.commit(); // Ép commit để cập nhật thông tin mới xuống DB
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        } finally {
            session.close();
        }
        return skill;
    }

    @Override
    public List<Skill> findByName(String keyword) {
        try (Session session = sessionFactory.openSession()) {
            TypedQuery<Skill> query = session.createNamedQuery("findByName", Skill.class);
            query.setParameter("keyword", "%" + keyword + "%");
            return query.getResultList();
        } // Dùng try-with-resources để tự động đóng session
    }

    @Override
    public List<Skill> findAll() {
        try (Session session = sessionFactory.openSession()) {
            session.clear(); // Xóa sạch cache cũ để lấy dữ liệu mới nhất dưới DB
            return session.createQuery("FROM Skill", Skill.class).list();
        } // Dùng try-with-resources để tự động đóng session
    }
}