create table Flight (airline char(32), origin char(32), destination char(32), duration int) ;

insert into Flight values('Delta', 'a', 'x', 3);
insert into Flight values('Delta', 'x', 'y', 3);
insert into Flight values('Emirates', 'y', 'z', 3);
insert into Flight values('Delta', 'z', 'b', 3);
insert into Flight values('United', 'a', 'c', 10);
insert into Flight values('United', 'c', 'b', 20);