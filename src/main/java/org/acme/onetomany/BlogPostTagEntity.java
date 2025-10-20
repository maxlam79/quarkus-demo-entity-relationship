package org.acme.onetomany;

import io.quarkus.hibernate.reactive.panache.PanacheEntityBase;
import jakarta.persistence.*;

@Entity
@Table( name = "t_blog_post_tag" )
public class BlogPostTagEntity extends PanacheEntityBase {

    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY )
    @Column( name = "id" )
    public Long id;

    @ManyToOne( fetch = FetchType.LAZY )
    @JoinColumn( name = "blog_post_id", referencedColumnName = "id" )
    public BlogPostEntity blogPostEntity;

    @Column( name = "tag", unique = true )
    public String tag;

}
