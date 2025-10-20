package org.acme.manytoone;

import io.quarkus.hibernate.reactive.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table( name = "t_project_status" )
public class ProjectStatusEntity extends PanacheEntityBase {

    public static final long PLANNING = 1;
    public static final long WORK_IN_PROGRESS = 2;
    public static final long COMPLETED = 3;
    public static final long CANCELED = 4;

    @Id
    @Column( name = "id" )
    public Long id;

    @Column( name = "status_name" )
    public String statusName;

}
