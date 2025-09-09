# notas-seguras
Aplicación web construida con Spring Boot que permite registrar usuarios, iniciar sesión y gestionar notas privadas. Incluye controles de seguridad como autenticación con cookies, validación de contraseñas fuertes y bloqueo de cuentas tras múltiples intentos fallidos.

Tecnologías usadas

Java 21

Spring Boot 3 (Web, Security, Data JPA)

H2 Database (en memoria para pruebas)

Maven

Cómo ejecutar el proyecto

Clonar este repositorio:

git clone https://github.com/tuusuario/notas-seguras.git
cd notas-seguras


Compilar y ejecutar:

mvn spring-boot:run


La aplicación correrá en:

http://localhost:8080

Usuarios demo

Puedes registrar nuevos usuarios o usar los de prueba:

Email: user@demo.com

Contraseña: Password1234

Endpoints principales
1. Registro
POST /auth/register
Body: { "email": "user@demo.com", "password": "Password1234" }


Valida contraseña fuerte antes de registrar.

2. Login
POST /login
Body: username=user@demo.com&password=Password1234


Devuelve cookie JSESSIONID en headers.

3. Perfil del usuario autenticado
GET /auth/me
Cookie: JSESSIONID=xxxxx


Muestra información del usuario autenticado.

4. Crear nota
POST /notes
Body: { "title": "Mi primera nota", "content": "Contenido secreto" }
Cookie: JSESSIONID=xxxxx

5. Listar notas del usuario
GET /notes
Cookie: JSESSIONID=xxxxx

Controles de seguridad implementados

Validación de contraseñas fuertes (mín. 10 caracteres, mayúscula, minúscula, número).

Bloqueo de cuenta tras 5 intentos fallidos de login (lockout temporal de 10 min).

Sesiones seguras con cookie HttpOnly.

Endpoints protegidos con autenticación (/notes solo accesible para usuarios logeados).

Manejo de intentos de fuerza bruta y acceso no autorizado.

Pruebas recomendadas

Intentar registrar con contraseña débil → rechazado.

Intentar login con clave incorrecta 5 veces → cuenta bloqueada (403).

Verificar en DevTools/Postman las cabeceras de seguridad (X-Frame-Options, nosniff, etc.).

Crear y listar notas con cookie de sesión → funciona.

Intentar acceder a /notes sin login → 403 Forbidden.
