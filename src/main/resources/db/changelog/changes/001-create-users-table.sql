--liquibase formatted sql

--changeset mname:1:create-user-counter-table
create table user_counter (
                            user_id int primary key ,
                            counter int not null,
                            version int not null
);
--rollback DROP TABLE user_counter;

--changeset mname:2:add-user-counter
insert into user_counter values (1, 0, 0);
insert into user_counter values (2, 0, 0);
insert into user_counter values (3, 0, 0);
insert into user_counter values (4, 0, 0);
insert into user_counter values (5, 0, 0);
insert into user_counter values (6, 0, 0);
insert into user_counter values (7, 0, 0);
--rollback delete from user_counter where user_id in (1, 2, 3, 4, 5, 6, 7);