package org.acme.manytoone;

import io.quarkus.test.hibernate.reactive.panache.TransactionalUniAsserter;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.vertx.RunOnVertxContext;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@QuarkusTest
@TestMethodOrder( MethodOrderer.OrderAnnotation.class )
public class ManyToOneTest {

    static UUID id = null;

    @Test
    @Order( 1 )
    @RunOnVertxContext
    public void testCreate( TransactionalUniAsserter asserter ) {
        asserter.execute( ( ) -> {
            return ProjectStatusEntity.< ProjectStatusEntity >findById( ProjectStatusEntity.PLANNING )
                    .flatMap( projectStatusEntity -> {
                        id = UUID.randomUUID( );

                        ProjectEntity projectEntity = new ProjectEntity( );
                        projectEntity.id = id;
                        projectEntity.projectName = "Project A";
                        projectEntity.projectStatusEntity = projectStatusEntity;

                        return projectEntity.< ProjectEntity >persistAndFlush( )
                                .map( entity -> {
                                    assertNotNull( entity );
                                    assertEquals( "Project A", entity.projectName );
                                    assertEquals( ProjectStatusEntity.PLANNING, entity.projectStatusEntity.id );

                                    return null;
                                } );
                    } );
        } );
    }

    @Test
    @Order( 2 )
    @RunOnVertxContext
    public void testUpdate( TransactionalUniAsserter asserter ) {
        asserter.execute( ( ) -> {
            return ProjectStatusEntity.< ProjectStatusEntity >findById( ProjectStatusEntity.CANCELED )
                    .flatMap( projectStatusEntity -> {
                        assertNotNull( projectStatusEntity );

                        return ProjectEntity.< ProjectEntity >findById( id )
                                .map( projectEntity -> {
                                    projectEntity.projectName = "Project A Renamed";
                                    projectEntity.projectStatusEntity = projectStatusEntity;

                                    return null;
                                } );
                    } );
        } );

        asserter.execute( ( ) -> {
            return ProjectEntity.< ProjectEntity >findById( id )
                    .map( projectEntity -> {

                        assertNotNull( projectEntity );
                        assertEquals( "Project A Renamed", projectEntity.projectName );
                        assertEquals( ProjectStatusEntity.CANCELED, projectEntity.projectStatusEntity.id );

                        return null;
                    } );
        } );
    }

    @Test
    @Order( 3 )
    @RunOnVertxContext
    public void testDelete( TransactionalUniAsserter asserter ) {
        asserter.execute( ( ) -> ProjectEntity.deleteById( id ) );
        asserter.assertEquals( ( ) -> ProjectEntity.count( "id", id ), 0L );
    }
}
