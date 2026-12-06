docker compose up -d

docker compose down

docker compose down -v para borrar tamén os datos almacenados

docker exec -it mensaxeria-mysql mysql -u mensaxeria -p mensaxeria

mysql -u root -p < database/schema.sql

SHOW TABLES;

SELECT * FROM usuarios;
SELECT * FROM amizades;
SELECT * FROM solicitudes;
