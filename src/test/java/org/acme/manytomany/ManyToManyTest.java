package org.acme.manytomany;

import io.quarkus.hibernate.reactive.panache.Panache;
import io.quarkus.test.hibernate.reactive.panache.TransactionalUniAsserter;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.vertx.RunOnVertxContext;
import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.groups.UniJoin;
import org.apache.commons.collections4.CollectionUtils;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.util.UUID;

@QuarkusTest
@TestMethodOrder( MethodOrderer.OrderAnnotation.class )
public class ManyToManyTest {

    @Test
    @Order( 1 )
    @RunOnVertxContext
    public void testCreate( TransactionalUniAsserter asserter ) {
        asserter.execute( ( ) -> {
            UniJoin.Builder b = Uni.join( ).builder( );

            for ( int i = 1; i <= 5; i++ ) {
                StudentEntity studentEntity = new StudentEntity( );
                studentEntity.id = UUID.randomUUID( );
                studentEntity.studentName = "Student " + i;

                CourseEntity courseEntity = new CourseEntity( );
                courseEntity.id = UUID.randomUUID( );
                courseEntity.courseName = "Course " + i;

                b.add( studentEntity.persist( ) );
                b.add( courseEntity.persist( ) );
            }

            return b.joinAll( )
                    .andFailFast( )
                    .map( r -> null );
        } );

        asserter.assertEquals( ( ) -> StudentEntity.count( ), 5L );
        asserter.assertEquals( ( ) -> CourseEntity.count( ), 5L );
    }

    @Test
    @Order( 2 )
    @RunOnVertxContext
    public void testUpdate( TransactionalUniAsserter asserter ) {
        asserter.execute( ( ) -> {
            Panache.withTransaction( ( ) -> {
                UniJoin.Builder b = Uni.join( ).builder( );

                b.add( StudentEntity.< StudentEntity >find( "studentName", "Student 1" )
                        .singleResult( )
                        .flatMap( student1 -> {

                            // For it to execute in a separate "logical execution context",
                            // which doesn't crash with the state of "JdbcValuesSourceProcessingState".
                            UniJoin.Builder< CourseEntity > b1 = Uni.join( ).builder( );
                            b1.add( Panache.withSession( ( ) -> CourseEntity.find( "courseName", "Course 1" ).singleResult( ) ) );
                            b1.add( Panache.withSession( ( ) -> CourseEntity.find( "courseName", "Course 2" ).singleResult( ) ) );

                            return b1.joinAll( )
                                    .andFailFast( )
                                    .map( courseEntityList -> {
                                        CollectionUtils.addAll( student1.courseEntityList, courseEntityList );

                                        return null;
                                    } );
                        } ) );

                b.add( StudentEntity.< StudentEntity >find( "studentName", "Student 2" )
                        .singleResult( )
                        .flatMap( student1 -> {

                            UniJoin.Builder< CourseEntity > b1 = Uni.join( ).builder( );
                            b1.add( Panache.withSession( ( ) -> CourseEntity.find( "courseName", "Course 2" ).singleResult( ) ) );
                            b1.add( Panache.withSession( ( ) -> CourseEntity.find( "courseName", "Course 3" ).singleResult( ) ) );

                            return b1.joinAll( )
                                    .andFailFast( )
                                    .map( courseEntityList -> {
                                        CollectionUtils.addAll( student1.courseEntityList, courseEntityList );

                                        return null;
                                    } );
                        } ) );

                b.add( StudentEntity.< StudentEntity >find( "studentName", "Student 3" )
                        .singleResult( )
                        .flatMap( student1 -> {

                            UniJoin.Builder< CourseEntity > b1 = Uni.join( ).builder( );
                            b1.add( Panache.withSession( ( ) -> CourseEntity.find( "courseName", "Course 3" ).singleResult( ) ) );
                            b1.add( Panache.withSession( ( ) -> CourseEntity.find( "courseName", "Course 4" ).singleResult( ) ) );

                            return b1.joinAll( )
                                    .andFailFast( )
                                    .map( courseEntityList -> {
                                        CollectionUtils.addAll( student1.courseEntityList, courseEntityList );

                                        return null;
                                    } );
                        } ) );

                b.add( StudentEntity.< StudentEntity >find( "studentName", "Student 4" )
                        .singleResult( )
                        .flatMap( student1 -> {

                            UniJoin.Builder< CourseEntity > b1 = Uni.join( ).builder( );
                            b1.add( Panache.withSession( ( ) -> CourseEntity.find( "courseName", "Course 4" ).singleResult( ) ) );
                            b1.add( Panache.withSession( ( ) -> CourseEntity.find( "courseName", "Course 5" ).singleResult( ) ) );

                            return b1.joinAll( )
                                    .andFailFast( )
                                    .map( courseEntityList -> {
                                        CollectionUtils.addAll( student1.courseEntityList, courseEntityList );

                                        return null;
                                    } );
                        } ) );

                b.add( StudentEntity.< StudentEntity >find( "studentName", "Student 5" )
                        .singleResult( )
                        .flatMap( student1 -> {

                            UniJoin.Builder< CourseEntity > b1 = Uni.join( ).builder( );
                            b1.add( Panache.withSession( ( ) -> CourseEntity.find( "courseName", "Course 5" ).singleResult( ) ) );
                            b1.add( Panache.withSession( ( ) -> CourseEntity.find( "courseName", "Course 1" ).singleResult( ) ) );

                            return b1.joinAll( )
                                    .andFailFast( )
                                    .map( courseEntityList -> {
                                        CollectionUtils.addAll( student1.courseEntityList, courseEntityList );

                                        return null;
                                    } );
                        } ) );

                return b.joinAll( )
                        .andFailFast( )
                        .map( r -> null );
            } );

        } );
    }

}
