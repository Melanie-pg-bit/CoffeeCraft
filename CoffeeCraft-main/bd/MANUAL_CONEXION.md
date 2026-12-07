# Conectar Java con PostgreSQL y MySQL (CoffeeCraft)

## 1. Crear la base de datos "coffeecraft"
PostgreSQL (psql o pgAdmin):   CREATE DATABASE coffeecraft;
MySQL (Workbench o consola):   CREATE DATABASE coffeecraft;

## 2. Descargar el driver JDBC (un .jar)
- PostgreSQL: postgresql-42.x.x.jar  (https://jdbc.postgresql.org/download/)
- MySQL:      mysql-connector-j-8.x.x.jar  (https://dev.mysql.com/downloads/connector/j/)

## 3. Agregar el .jar al proyecto en VS Code
1. Crea la carpeta  lib  en la raíz del proyecto y copia ahí el .jar.
2. En el panel "JAVA PROJECTS" abre "Referenced Libraries" y pulsa "+" (o agrega "lib/**/*.jar").
3. Si ejecutas por consola:  java -cp "out;lib/*" coffeecraft.Main   (en Linux/Mac usa ":" en vez de ";")

## 4. Configurar la conexión
Dentro de CoffeeCraft (como administrador): menú "Base de datos" (Ctrl+8) > "Configurar conexión".
Elige PostgreSQL o MySQL, escribe usuario y contraseña, pulsa "Probar" y "Guardar".
Se crea el archivo bd.properties. URLs:
  PostgreSQL: jdbc:postgresql://localhost:5432/coffeecraft
  MySQL:      jdbc:mysql://localhost:3306/coffeecraft

## 5. Cargar los scripts (ejercicio 2)
  psql -U postgres -d coffeecraft -f bd/01_esquema.sql   (luego 02 y 03)
  MySQL: mysql -u root -p coffeecraft < bd/01_esquema.sql   (luego 02 y 03)
O desde la app: "Crear tablas" y "Guardar en la BD".

## Errores frecuentes
- "No se encontró el driver JDBC": falta el .jar en lib / Referenced Libraries.
- "Connection refused": el servidor no está iniciado o el puerto es otro.
- "password authentication failed": usuario o contraseña incorrectos.
- "database coffeecraft does not exist": falta el CREATE DATABASE.