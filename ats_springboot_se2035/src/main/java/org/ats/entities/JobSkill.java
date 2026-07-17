package org.ats.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "job_skills")
@Getter@Setter
public class JobSkill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "skill_id", referencedColumnName = "id")
    private Skill skill; // 1,3
    
    @JoinColumn(name = "job_id", referencedColumnName = "id")
    @ManyToOne(fetch = FetchType.LAZY)
    private Job job;
}
