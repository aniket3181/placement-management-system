package com.placement.pms.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "skills")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"students", "jobs"})
public class Skill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    // Inverse side - excluded from toString/equals to avoid circular references
    @ManyToMany(mappedBy = "skills")
    @JsonIgnore
    @Builder.Default
    private Set<Student> students = new HashSet<>();

    @ManyToMany(mappedBy = "requiredSkills")
    @JsonIgnore
    @Builder.Default
    private Set<Job> jobs = new HashSet<>();
}
