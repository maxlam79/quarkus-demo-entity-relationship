package org.acme.onetoone;

import io.quarkus.hibernate.reactive.panache.PanacheEntityBase;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table( name = "t_client" )
public class ClientEntity extends PanacheEntityBase {

    @Id
    @Column( name = "id" )
    public UUID id;

    @Column( name = "first_name" )
    public String firstName;

    @Column( name = "last_name" )
    public String lastName;

    // Cascading is about what to do with the owning relationship
    // Here, ClientEntity owns the relationship with clientContactEntity
    // If ClientEntity is deleted, updated or any other operation, it is propagated to the clientContactEntity as well.
    @OneToOne( cascade = CascadeType.ALL, mappedBy = "clientEntity", orphanRemoval = true )
    public ClientContactEntity clientContactEntity;

}
