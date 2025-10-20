package org.acme.onetomany;

import io.quarkus.test.hibernate.reactive.panache.TransactionalUniAsserter;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.vertx.RunOnVertxContext;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
@TestMethodOrder( MethodOrderer.OrderAnnotation.class )
public class OneToManyTest {

    static Long id = null;

    @Test
    @Order( 1 )
    @RunOnVertxContext
    public void testCreateCascade( TransactionalUniAsserter asserter ) {
        asserter.execute( ( ) -> {
            BlogPostEntity blogPostEntity = new BlogPostEntity( );
            blogPostEntity.title = "Panache Association";
            blogPostEntity.content = "Very very lengthy content on association";
            blogPostEntity.tagList = new ArrayList<>( ) {{
                BlogPostTagEntity tag1 = new BlogPostTagEntity( );
                tag1.tag = "NodeJS";
                tag1.blogPostEntity = blogPostEntity;
                add( tag1 );

                BlogPostTagEntity tag2 = new BlogPostTagEntity( );
                tag2.tag = "Express";
                tag2.blogPostEntity = blogPostEntity;
                add( tag2 );
            }};

            return blogPostEntity.< BlogPostEntity >persistAndFlush( )
                    .map( entity -> {
                        id = entity.id;

                        assertTrue( entity.id > 0 );
                        assertEquals( 2, entity.tagList.size( ) );

                        return null;
                    } );
        } );
    }

    @Test
    @Order( 2 )
    @RunOnVertxContext
    public void testUpdateCascade( TransactionalUniAsserter asserter ) {
        asserter.execute( ( ) -> {
            return BlogPostEntity.< BlogPostEntity >findById( id )
                    .map( blogPostEntity -> {
                        blogPostEntity.title = "Quarkus Hibernate association";
                        blogPostEntity.content = "I have decided to change the contents...";
                        blogPostEntity.tagList.clear( );

                        BlogPostTagEntity tag1 = new BlogPostTagEntity( );
                        tag1.tag = "Java";
                        tag1.blogPostEntity = blogPostEntity;
                        blogPostEntity.tagList.add( tag1 );

                        BlogPostTagEntity tag2 = new BlogPostTagEntity( );
                        tag2.tag = "Quarkus";
                        tag2.blogPostEntity = blogPostEntity;
                        blogPostEntity.tagList.add( tag2 );

                        BlogPostTagEntity tag3 = new BlogPostTagEntity( );
                        tag3.tag = "Hibernate";
                        tag3.blogPostEntity = blogPostEntity;
                        blogPostEntity.tagList.add( tag3 );

                        return null;
                    } );
        } );

        asserter.execute( ( ) -> {
            return BlogPostEntity.< BlogPostEntity >findById( id )
                    .map( blogPostEntity -> {
                        assertEquals( "Quarkus Hibernate association", blogPostEntity.title );
                        assertEquals( "I have decided to change the contents...", blogPostEntity.content );
                        assertEquals( 3, blogPostEntity.tagList.size( ) );

                        Set< String > tagSet = new HashSet<>( ) {{
                            add( "Java" );
                            add( "Quarkus" );
                            add( "Hibernate" );
                        }};

                        for ( BlogPostTagEntity tagEntity : blogPostEntity.tagList ) {
                            assertTrue( tagSet.contains( tagEntity.tag ) );
                        }

                        return null;
                    } );
        } );
    }

    @Test
    @Order( 3 )
    @RunOnVertxContext
    public void testDeleteCascade( TransactionalUniAsserter asserter ) {
        asserter.execute( ( ) -> BlogPostEntity.deleteById( id ) );
        asserter.assertEquals( ( ) -> BlogPostEntity.count( ), 0L );
        asserter.assertEquals( ( ) -> BlogPostTagEntity.count( ), 0L );
    }

}
