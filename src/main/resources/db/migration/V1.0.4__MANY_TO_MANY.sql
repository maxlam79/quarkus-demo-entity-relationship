-- Many-To-Many
CREATE TABLE t_course
(
    id          UUID         NOT NULL PRIMARY KEY,
    course_name varchar(250) NOT NULL UNIQUE
);

CREATE TABLE t_student
(
    id           UUID         NOT NULL PRIMARY KEY,
    student_name varchar(250) NOT NULL
);

CREATE TABLE t_student_course_map
(
    course_id  UUID NOT NULL REFERENCES t_course (id),
    student_id UUID NOT NULL REFERENCES t_student (id),
    PRIMARY KEY (course_id, student_id)
);
