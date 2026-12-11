# Problemas del despliegue en la nube: D Mascota

Despliegue en Railway (región us-east): 4 servicios. Son el frontend (nginx), clientes-mascotas-service, citas-service y MySQL 9.

## 1. Problemas que tuvimos y cómo los resolvimos

| # | Problema | Causa | Solución |
|---|---|---|---|
| 1 | Falló la construcción de clientes-mascotas-service | Railway construyó los dos servicios a la vez y Maven Central rechazó tantas descargas seguidas (error 429, demasiadas peticiones). | Volvimos a desplegar ese servicio y construyó bien. |
| 2 | El servicio no respondía en la nube | En local usamos los puertos 8081 y 8082, pero Railway asigna el puerto de cada contenedor con la variable `PORT`. | `server.port: ${PORT:${SERVER_PORT:8081}}`: usa el puerto de Railway y, si no existe, el local. |
| 3 | El frontend no encontraba los servicios | Las direcciones estaban fijas en `localhost`, que en la nube no existe. | Creamos `frontend/config.js`, que detecta si la página corre en local o en la nube y elige las URLs correctas. |
| 4 | Dónde guardar las claves de la base de datos | El repositorio es público y las claves no pueden quedar en el código. | Van como variables de entorno en Railway (`SPRING_DATASOURCE_URL`, `USERNAME`, `PASSWORD`). El código solo tiene el valor local por defecto. |
| 5 | Los mensajes de error llegaban vacíos | Spring Boot 4 cambió el nombre de la propiedad: `server.error.include-message` ya no funciona. | Usamos `spring.web.error.include-message: always`. |
| 6 | citas-service tenía que encontrar a clientes-mascotas | En la nube cada servicio tiene su propia dirección. | Variable `CLIENTES_SERVICE_URL` con la URL pública de clientes-mascotas. |

## 2. Riesgos que todavía tiene el despliegue

| Riesgo | Qué pasaría | Cómo se mejoraría |
|---|---|---|
| Costo por memoria | Java usa unos 300 MB por servicio, y Railway cobra sobre todo la RAM (unos US$ 11 al mes). Si se acaba el crédito, los servicios se apagan. | Limitar la memoria de Java o compilar con GraalVM (imagen nativa). |
| Dependencia entre servicios | Si se cae clientes-mascotas, citas no puede crear citas. | Ya responde un error 503 con mensaje claro y no guarda nada. Se podría agregar reintentos o un circuit breaker. |
| Seguridad | El login es de demostración y la API es pública: cualquiera con la URL puede registrar datos. | Autenticación con JWT y un API Gateway delante de los servicios. |
| Una sola región y una copia | Si falla la región us-east o el contenedor, el sistema queda caído hasta que Railway lo reinicie. | Más réplicas y respaldos automáticos de la base de datos. |
| Llamada por internet | citas llama a clientes por su URL pública (HTTPS) y no por la red privada, lo que es un poco más lento. | Usar la red privada de Railway (`*.railway.internal`). |
| Primera carga lenta | Si los servicios estuvieron un rato sin uso, la primera petición puede tardar unos segundos. | Abrir la página unos minutos antes de presentar. |

## 3. Cómo comprobamos que funciona

Pruebas automáticas: `bash pruebas-api.sh <URL clientes> <URL citas>` contra la nube: 29 correctas, 0 fallidas.
Prueba manual en la página: registrar un cliente y una mascota, y agendar una cita.
Consumo medido con `railway metrics`: unos 0.97 GB de RAM en total y CPU casi en cero.
