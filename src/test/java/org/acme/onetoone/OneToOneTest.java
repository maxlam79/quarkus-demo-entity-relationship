package org.acme.onetoone;

import io.quarkus.test.hibernate.reactive.panache.TransactionalUniAsserter;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.vertx.RunOnVertxContext;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@QuarkusTest
@TestMethodOrder( MethodOrderer.OrderAnnotation.class )
public class OneToOneTest {

    static UUID id = null;

    @Test
    @RunOnVertxContext
    @Order( 1 )
    public void testCreateCascade( TransactionalUniAsserter asserter ) {

        asserter.execute( ( ) -> {
            id = UUID.randomUUID( );

            ClientEntity clientEntity = new ClientEntity( );
            clientEntity.id = id;
            clientEntity.firstName = "John";
            clientEntity.lastName = "Doe";

            ClientContactEntity clientContactEntity = new ClientContactEntity( );
            clientContactEntity.id = id;
            clientContactEntity.email = "xyz@xyz.com";
            clientContactEntity.mobile = "+10232392938";
            clientContactEntity.clientEntity = clientEntity;

            clientEntity.clientContactEntity = clientContactEntity;

            return clientEntity.< ClientEntity >persistAndFlush( )
                    .map( entity -> {
                        assertEquals( "John", entity.firstName );
                        assertEquals( "Doe", entity.lastName );

                        assertEquals( "xyz@xyz.com", entity.clientContactEntity.email );
                        assertEquals( "+10232392938", entity.clientContactEntity.mobile );

                        return null;
                    } );
        } );
    }

    @Test
    @RunOnVertxContext
    @Order( 2 )
    public void testUpdateCascade( TransactionalUniAsserter asserter ) {
        asserter.execute( ( ) -> {
            return ClientEntity.< ClientEntity >findById( id )
                    .map( clientEntity -> {
                        clientEntity.firstName = "John1";
                        clientEntity.lastName = "Doe1";

                        ClientContactEntity clientContactEntity = clientEntity.clientContactEntity;
                        clientContactEntity.email = "xyz1@xyz.com";
                        clientContactEntity.mobile = "+10232392939";

                        return null;
                    } );
        } );

        asserter.execute( ( ) -> {
            return ClientEntity.< ClientEntity >findById( id )
                    .map( clientEntity -> {
                        assertEquals( "John1", clientEntity.firstName );
                        assertEquals( "Doe1", clientEntity.lastName );

                        ClientContactEntity clientContactEntity = clientEntity.clientContactEntity;
                        assertEquals( "xyz1@xyz.com", clientContactEntity.email );
                        assertEquals( "+10232392939", clientContactEntity.mobile );

                        return null;
                    } );
        } );
    }

    @Test
    @RunOnVertxContext
    @Order( 3 )
    public void testDeleteCascade( TransactionalUniAsserter asserter ) {
        asserter.execute( ( ) -> {
            return ClientEntity.count( "id", id )
                    .flatMap( c1 -> {
                        assertEquals( 1, c1 );

                        return ClientContactEntity.count( "id", id )
                                .map( c2 -> {
                                    assertEquals( 1, c2 );

                                    return null;
                                } );
                    } );
        } );

        asserter.execute( ( ) -> ClientEntity.deleteById( id ) );

        asserter.execute( ( ) -> {
            return ClientEntity.count( "id", id )
                    .flatMap( c1 -> {
                        assertEquals( 0, c1 );

                        return ClientContactEntity.count( "id", id )
                                .map( c2 -> {
                                    assertEquals( 0, c2 );

                                    return null;
                                } );
                    } );
        } );
    }

}
