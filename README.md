Para executar o servidor, fai falta ter docker para manter a persistencia da base de datos.
A partir diso, hai un script docker-compose.yml que establece o entorno da BD usando MySQL.

A serie de comandos que hai que realizar para executar o programa é, dende a root:

./gradlew clean build

docker compose up -d

Este comando a veces da erro por estar o daemon ocupado, comprobar se é o caso facendo docker compose ps e, se non mostra o proceso executándose, voltar a realizar o comando anterior

Despois, abrir unha terminal para o servidor e facer ./gradlew runServer

Finalmente, para os clientes, executar ./gradlew runClient

Para apagar o contenedor de docker, executar
docker compose down    para manter a persistencia ou
docker compose down -v para borrar tamén os datos almacenados

Introducir por exemplo localhost 1099



docker exec -it mensaxeria-mysql mysql -u mensaxeria -p mensaxeria

mysql -u root -p < database/schema.sql

SHOW TABLES;

SELECT * FROM usuarios;
SELECT * FROM amizades;
SELECT * FROM solicitudes;
