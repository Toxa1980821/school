-- 1. Студенты в возрасте от 10 до 20
select * from student where age between 10 and 20;

-- 2. Только имена всех студентов
select name from student;

-- 3. Студенты, у которых в имени есть буква «О»
select * from student where name ilike '%о%';

-- 4. Студенты, у которых возраст меньше идентификатора
select * from student where age < id;

-- 5. Все студенты, упорядоченные по возрасту
select * from student order by age;
