# Afinidad (sitio web de pryFinalSistemas)

Sitio estático (HTML + CSS + JavaScript, sin dependencias de build) que consume la API REST de
[pryFinalSistemas](../README.md). Funciones:

- Crear cuenta e iniciar sesión (JWT Bearer, se guarda en `sessionStorage`).
- Editar el perfil propio (`PUT /api/usuarios/{id}`).
- Elegir intereses: relación **muchos a muchos** Usuario ↔ Interés
  (`PUT`/`DELETE /api/usuarios/{id}/intereses/{interesId}`).
- Descubrir otros perfiles ordenados por intereses en común (`GET /api/usuarios`).

## Ejecutar

1. Desde la raíz del repositorio, levanta la API: `./mvnw spring-boot:run` (puerto 8080). Swagger: <http://localhost:8080/swagger-ui/index.html>.
2. Sirve el directorio `web/` por HTTP (no abras el archivo con `file://`, CORS lo rechazaría):

   ```bash
   cd web
   python3 -m http.server 8000
   ```

   La API permite por defecto los orígenes `localhost:5500`, `127.0.0.1:5500`, `localhost:8000` y `localhost:3000`.
   Para otro origen (por ejemplo GitHub Pages) arranca la API con `DEMO_CORS_ORIGINS=https://usuario.github.io`.

3. Para apuntar a otra API cambia la constante `API_URL` al inicio del `<script>` de `index.html`.

## Publicar en GitHub Pages

La opción *Deploy from a branch* solo publica `/` o `/docs`, así que para publicar `web/` usa
*Settings → Pages → Source: GitHub Actions* con un flujo que suba esa carpeta. La API debe estar desplegada
con HTTPS y su CORS debe incluir el dominio de Pages.
