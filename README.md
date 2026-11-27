# pryFinalSistemas
En este repositorio subiremos los archivos de el proyecto.

# Descripción general del proyecto
	Buscaremos generar una aplicación de citas con backend que permita a los usuarios registrarse, crear un perfil, descubrir mas perfiles con un sistema tipo swipe y entablar conversaciones entre matchs.

# Lista de integrantes del equipo
	Baez Chávez Getzel Uriel
	Magdaleno Ayala José Abraham
	Zapata Macias Donovan Enrique

# Tabla de requerimientos (primeros 5 requerimientos a cubrir)
	Gestion de perfiles: Registrar usuario, actualizar perfil (foto, biografia, edad, genero, intereses).
	Preferencias de busqueda: Definir preferencias de busqueda (rango de edad, distancia maxima, genero, intereses).
	Swipe y Matchs: Mostrar perfiles compatibles con las preferencias de búsqueda y permitir al usuario dar "Me gusta" o "Descartar", si dos usuarios se dan un "Me gusta" mutuamente se generará un match. 
	Chat de matchs:
	Notificaiones
	
# Lista de funcionalidades que creen podrían resolverse con paquetes que el framework springboot pueda proporcionar (ejemplo: autenticación, seguridad, logs, conexión a base de datos, documentación)
	Autenticacion
	Relacion de datos
	Validacion de datos
	API
	Logs

# Diagrama de relaciones

```mermaid
erDiagram
    ESTATUS_CUENTA ||--o{ USUARIO : "tiene"
    PLAN_SUSCRIPCION ||--o{ USUARIO : "tiene"
    USUARIO ||--|| CUENTA : "se autentica con"
    USUARIO }o--o{ INTERES : "usuario_intereses"

    CUENTA {
        Long id
        String correo UK
        String passwordHash
        String rol
        Long usuario_id FK
    }

    INTERES {
        Long id
        String nombre
        String categoria
    }

    ESTATUS_CUENTA {
        Long id
        String nombre
        String descripcion
    }

    PLAN_SUSCRIPCION {
        Long id
        String nombre
        Double precio
    }

    USUARIO {
        Long id
        String nombre
        String correo UK
        String foto
        String biografia
        Integer edad
        String genero
        Long estatus_cuenta_id FK
        Long plan_suscripcion_id FK
    }
```

# Ejecución
	API: ./mvnw spring-boot:run (puerto 8080)
	Swagger: http://localhost:8080/swagger-ui/index.html
	Sitio web: ver web/README.md
	Detalle de JWT, Swagger y endpoints: ver CAMBIOS.md
