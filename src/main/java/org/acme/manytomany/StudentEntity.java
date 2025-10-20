package org.acme.manytomany;

import io.quarkus.hibernate.reactive.panache.PanacheEntityBase;
import jakarta.persistence.*;

import java.util.Set;
import java.util.UUID;

@Entity
@Table( name = "t_student" )
public class StudentEntity extends PanacheEntityBase {

    @Id
    @Column( name = "id" )
    public UUID id;

    @Column( name = "student_name", unique = true )
    public String studentName;

    @ManyToMany( fetch = FetchType.EAGER )
    @JoinTable(
            name = "t_student_course_map",
            joinColumns = @JoinColumn( name = "student_id" ),
            inverseJoinColumns = @JoinColumn( name = "course_id" )
    )
    public Set< CourseEntity > courseEntityList;

}
