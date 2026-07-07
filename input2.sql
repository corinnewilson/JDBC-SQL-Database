create table Flight (airline char(32), origin char(32), destination char(32), duration int) ;

insert into Flight values('United', 'a', 'c', 10);
insert into Flight values('United', 'c', 'b', 20);
insert into Flight values('United', 'a', 'x', 3);
insert into Flight values('United', 'x', 'y', 3);
insert into Flight values('United', 'y', 'z', 3);
insert into Flight values('United', 'z', 'b', 3);