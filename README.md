# Sistema de control de químicos para la lavandería SRH

Proyecto final de Desarrollo de Aplicaciones Web I. Cibertec, ciclo V, sección T5FO, grupo 16.

Integrantes:

- Jan Giovanni Pimentel Lugo (i202336917)
- Julio Antonio Blas Durand (i202409823)

Docente: Franklin Cappa

## Qué hace

Logística registra los galones que llegan y el sistema los convierte a kilos. El lavandero descuenta con su DNI los kilos que usó. El panel muestra el stock, los días que alcanza y cuándo conviene pedir.

## Tecnologías

- Backend: Java 25, Spring Boot, Spring Data JPA, Spring Security y JUnit
- Frontend: Angular y TypeScript
- Base de datos: SQL Server

## Carpetas

| Carpeta | Contenido |
|---|---|
| `backend` | API REST |
| `frontend` | Aplicación web |
| `database` | Scripts de la base de datos |
| `postman` | Colección para probar la API |
| `capturas` | Pantallas del sistema, Postman, SQL Server e IntelliJ |
| `informe` | Informe y diagramas |
| `presentacion` | Presentación, exposición y guía del código |
| `maquetas` | Modelos del panel |
| `entrega` | Archivos finales en .doc, .ppt y .zip |

## Base de datos

- `BD_QUIMICOS_SRH_ACTUAL.sql` crea la base con los datos guardados el 16/12/2026.
- `BD_QUIMICOS_SRH.sql` crea la base con datos de prueba de los últimos 30 días.

Los dos scripts borran la base `BD_QUIMICOS_SRH` si ya existe. Se ejecuta solo uno.

## Cómo ejecutar

Los pasos están en `COMO_EJECUTAR.txt`. Los usuarios de prueba están en `database/usuarios_de_prueba.txt`.
