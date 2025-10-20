package org.acme.session;

import io.quarkus.hibernate.reactive.panache.Panache;
import io.quarkus.logging.Log;
import io.quarkus.test.hibernate.reactive.panache.TransactionalUniAsserter;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.vertx.RunOnVertxContext;
import io.smallrye.mutiny.Uni;
import io.vertx.core.Vertx;
import jakarta.inject.Inject;
import org.acme.manytomany.CourseEntity;
import org.acme.manytomany.StudentEntity;
import org.hibernate.reactive.mutiny.Mutiny;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

@QuarkusTest
@TestMethodOrder( MethodOrderer.OrderAnnotation.class )
public class SessionInvestigateTest {

    @Inject
    Mutiny.SessionFactory sf;

    //@Test
    @RunOnVertxContext
    @Order( 1 )
    public void checkSession1( TransactionalUniAsserter asserter ) {
        asserter.execute( ( ) -> {
            return sf.withSession( s1 -> {
                return Panache.withSession( ( ) -> {
                    return CourseEntity.getSession( )
                            .map( s2 -> {
                                // Will return true, it is the same instance
                                Log.info( "s1 == s2: " + ( s1 == s2 ) );
                                Log.info( "Vertx content: " + Vertx.currentContext( ).toString( ) + " ;; Thread name: " + Thread.currentThread( ).getName( ) );

                                return null;
                            } );
                } );
            } );
        } );
    }

    // @Test
    @RunOnVertxContext
    @Order( 2 )
    public void checkSession2( TransactionalUniAsserter asserter ) {
        asserter.execute( ( ) -> {
            return Panache.withTransaction( ( ) -> {
                return Uni.join( ).all(
                                sf.withSession( ( s1 ) -> {
                                    Log.info( "Vertx content: " + Vertx.currentContext( ).toString( ) + " ;; Thread name: " + Thread.currentThread( ).getName( ) );
                                    return Uni.createFrom( ).item( s1 );
                                } ),
                                sf.withSession( ( s2 ) -> {
                                    Log.info( "Vertx content: " + Vertx.currentContext( ).toString( ) + " ;; Thread name: " + Thread.currentThread( ).getName( ) );
                                    return Uni.createFrom( ).item( s2 );
                                } )
                        ).andFailFast( )
                        .map( sList -> {
                            Mutiny.Session s1 = sList.get( 0 );
                            Mutiny.Session s2 = sList.get( 1 );

                            // Will return true, it is the same instance
                            Log.info( "s1 == s2: " + ( s1 == s2 ) );
                            Log.info( "Vertx content: " + Vertx.currentContext( ).toString( ) + " ;; Thread name: " + Thread.currentThread( ).getName( ) );

                            return null;
                        } );
            } );
        } );
    }

    @Test
    @RunOnVertxContext
    @Order( 3 )
    public void checkSession3( TransactionalUniAsserter asserter ) {

        asserter.execute( ( ) -> {
            return Panache.withTransaction( ( ) -> {
                return Uni.join( ).all(
                                sf.withSession( ( s ) -> {
                                    Log.info( "Vertx content: " + Vertx.currentContext( ).toString( ) + " ;; Thread name: " + Thread.currentThread( ).getName( ) );
                                    return Uni.createFrom( ).item( s );
                                } ),
                                StudentEntity.getSession( )
                        ).andFailFast( )
                        .map( sList -> {
                            Mutiny.Session s1 = sList.get( 0 );
                            Mutiny.Session s2 = sList.get( 1 );

                            Log.info( "s1 == s2: " + ( s1 == s2 ) );
                            Log.info( "Vertx content: " + Vertx.currentContext( ).toString( ) + " ;; Thread name: " + Thread.currentThread( ).getName( ) );

                            return null;
                        } );
            } );
        } );

        asserter.execute( ( ) -> {
            return Uni.join( ).all(
                            sf.withSession( ( s ) -> {
                                Log.info( "Vertx content: " + Vertx.currentContext( ).toString( ) + " ;; Thread name: " + Thread.currentThread( ).getName( ) );
                                return Uni.createFrom( ).item( s );
                            } ),
                            StudentEntity.getSession( )
                    ).andFailFast( )
                    .map( sList -> {
                        Mutiny.Session s1 = sList.get( 0 );
                        Mutiny.Session s2 = sList.get( 1 );

                        Log.info( "s1 == s2: " + ( s1 == s2 ) );
                        Log.info( "Vertx content: " + Vertx.currentContext( ).toString( ) + " ;; Thread name: " + Thread.currentThread( ).getName( ) );

                        return null;
                    } );
        } );
    }

}
