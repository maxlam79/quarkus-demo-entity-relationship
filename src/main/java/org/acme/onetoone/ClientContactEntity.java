package org.acme.onetoone;

import io.quarkus.hibernate.reactive.panache.PanacheEntityBase;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table( name = "t_client_contact" )
public class ClientContactEntity extends PanacheEntityBase {

    @Id
    @Column( name = "id" )
    public UUID id;

    @Column( name = "email" )
    public String email;

    @Column( name = "mobile" )
    public String mobile;

    @OneToOne
    @MapsId
    @JoinColumn( name = "id" )
    public ClientEntity clientEntity;
}
