package org.acme.manytoone;

import io.quarkus.hibernate.reactive.panache.PanacheEntityBase;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table( name = "t_project" )
public class ProjectEntity extends PanacheEntityBase {

    @Id
    @Column( name = "id" )
    public UUID id;

    @Column( name = "project_name" )
    public String projectName;

    // Do no cascade, because it is dangerous
    @ManyToOne
    @JoinColumn( name = "project_status_id", referencedColumnName = "id" )
    public ProjectStatusEntity projectStatusEntity;

}
