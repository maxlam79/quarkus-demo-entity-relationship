package org.acme.onetomany;

import io.quarkus.hibernate.reactive.panache.PanacheEntityBase;
import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.List;

@Entity
@Table( name = "t_blog_post" )
public class BlogPostEntity extends PanacheEntityBase {

    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY )
    @Column( name = "id" )
    public Long id;

    @Column( name = "title", unique = true )
    public String title;

    @Column( name = "content" )
    public String content;

    @Column( name = "last_updated_timestamp" )
    public OffsetDateTime lastUpdatedTimestamp;

    @OneToMany( mappedBy = "blogPostEntity", fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true )
    @OrderBy( "tag asc" )
    public List< BlogPostTagEntity > tagList;

    @PrePersist
    @PreUpdate
    void refreshLastUpdatedTimestamp( ) {
        this.lastUpdatedTimestamp = OffsetDateTime.now( );
    }
}
