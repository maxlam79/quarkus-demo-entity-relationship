package org.acme.manytomany;

import io.quarkus.hibernate.reactive.panache.PanacheEntityBase;
import jakarta.persistence.*;

import java.util.Set;
import java.util.UUID;

@Entity
@Table( name = "t_course" )
public class CourseEntity extends PanacheEntityBase {

    @Id
    @Column( name = "id" )
    public UUID id;

    @Column( name = "course_name" )
    public String courseName;

    @ManyToMany( fetch = FetchType.EAGER )
    @JoinTable(
            name = "t_student_course_map",
            joinColumns = @JoinColumn( name = "course_id" ),
            inverseJoinColumns = @JoinColumn( name = "student_id" )
    )
    public Set< StudentEntity > studentEntityList;
}
