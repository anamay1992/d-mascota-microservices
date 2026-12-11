# Guion de exposición: D Mascota (10 minutos, 6 personas)

Va de la mano con la presentación de 20 diapositivas (`D_Mascota_Presentacion.pptx`). Cada persona tiene sus diapositivas y su tiempo. Léanlo dos o tres veces y después díganlo con sus palabras; leído suena a robot.

| # | Tema | Diapositivas | Tiempo | Reloj |
|---|---|---|---|---|
| 1 | El problema y la idea | 1 a 5 | 1:30 | 0:00 a 1:30 |
| 2 | Arquitectura de microservicios | 6 a 8 | 1:30 | 1:30 a 3:00 |
| 3 | Servicio de clientes y mascotas | 9 a 11 | 1:15 | 3:00 a 4:15 |
| 4 | Servicio de citas | 12 a 14 | 1:00 | 4:15 a 5:15 |
| 5 | Demo y pruebas en la nube (parte funcional) | 15 a 17 | 2:15 | 5:15 a 7:30 |
| 6 | Diagrama físico, logs en Railway, costos y cierre (parte funcional) | 18 a 20 | 2:30 | 7:30 a 10:00 |

Teoría: 5:15. Parte funcional, toda en la nube: 4:45. Lo local queda como plan B, solo si el profesor lo pide.

---

## Persona 1: el problema y la idea (1:30) · diapositivas 1 a 5

> **[Diap. 1]** Buenas noches, profesor, compañeros. Nosotros hicimos D Mascota, un sistema de citas para veterinarias.
>
> **[Diap. 2]** Les vamos a contar el problema, cómo lo armamos y después lo van a ver funcionando en la nube.
>
> **[Diap. 3]** El problema lo vemos en muchas veterinarias pequeñas, las de barrio. Las citas se manejan a mano, en un cuaderno o en el WhatsApp. ¿Qué pasa? Que a veces dan dos citas para el mismo horario. Los datos de los clientes y de sus mascotas están dispersos y cuesta encontrarlos. No hay un control de horarios, ni del estado de cada cita, ni del historial de la mascota. Y cuando hay que confirmar o mover una cita, se pierde tiempo buscando el teléfono del dueño.
>
> Al final eso trae errores de horario, se pierde información y la atención a las mascotas es menos eficiente.
>
> **[Diap. 4]** D Mascota resuelve eso. Registra a los clientes y a sus mascotas, agenda las citas de forma ordenada, no deja que se crucen los horarios, tiene toda la información en un solo lugar y maneja el estado de cada cita: pendiente, confirmada, atendida o cancelada.
>
> **[Diap. 5]** En números: dos microservicios, dos bases de datos, once endpoints y veintinueve pruebas automáticas. Mi compañero les explica cómo está armado.

## Persona 2: arquitectura (1:30) · diapositivas 6 a 8

> **[Diap. 6]** Gracias. En vez de una sola aplicación que hace todo, la partimos en dos servicios: clientes-mascotas, en el puerto 8081, que maneja dueños y mascotas, y citas, en el 8082. Cada uno tiene su propia base de datos en MySQL y no comparten tablas. Si uno necesita un dato del otro, se lo pide por su API.
>
> **[Diap. 7]** ¿La ventaja? Si se cae citas, igual puedes registrar clientes. Si un día hay mucha demanda de citas, escalas solo ese servicio. Y cada uno del equipo puede trabajar en su servicio sin pisarse.
>
> **[Diap. 8]** Está hecho en Java 21 con Spring Boot. Cada servicio tiene su Dockerfile para correr igual en la laptop y en la nube, que es Railway. El frontend es una página sencilla en HTML y JavaScript.

## Persona 3: clientes y mascotas (1:15) · diapositivas 9 a 11

> **[Diap. 9]** Este servicio guarda a los dueños, con DNI, nombre, teléfono y correo, y a sus mascotas. Un dueño puede tener varias mascotas.
>
> **[Diap. 10]** Estos son sus endpoints: registrar y listar clientes, registrar mascotas y ver las mascotas de cada dueño.
>
> **[Diap. 11]** Lo que más cuidamos fueron las validaciones. No deja registrar dos clientes con el mismo DNI ni el mismo correo, eso es un 409. Si falta un dato o el correo está mal escrito, un 400. Y si registras una mascota para un dueño que no existe, un 404. Todos los mensajes salen en español y la página los muestra tal cual.

## Persona 4: citas (1:00) · diapositivas 12 a 14

> **[Diap. 12]** Este servicio agenda las citas. Como vieron al inicio, cada cita tiene estado: nace pendiente, se confirma, se atiende, y se puede cancelar en cualquier momento.
>
> **[Diap. 13]** Lo interesante es que citas no tiene la tabla de mascotas. Cuando creas una cita, le pregunta al otro servicio por HTTP si esa mascota existe y de ahí saca quién es el dueño. Si el otro servicio está caído, responde un error claro y no guarda nada.
>
> **[Diap. 14]** Además tiene sus reglas: no acepta dos citas a la misma hora, no deja agendar en una fecha que ya pasó y solo acepta los cuatro estados válidos. Ahora sí, véanlo funcionando.

## Persona 5: demo y pruebas en la nube (2:15) · diapositivas 15 a 17

*(Antes: en el navegador, tres pestañas abiertas: el health de clientes, el health de citas y la página de la nube con la sesión iniciada. Git Bash abierto en la carpeta del proyecto con el comando de pruebas listo para pegar.)*

> **[Diap. 15]** Ahora sí, lo vemos funcionando, y todo esto está en la nube, en Railway. Primero, que los microservicios estén vivos.

*(Muestra las dos pestañas de health.)*

> Este es clientes y este es citas: los dos responden "status UP". Y esta es la página, que también está en Railway. Entro con admin y 1234.

*(Cambia a la página de la nube. **Diap. 16** queda de fondo como guía.)*

> Registro un cliente… listo, aparece en la tabla. Si lo intento otra vez con el mismo DNI, me dice "Ya existe un cliente con ese DNI".
>
> Le agrego una mascota, Luna, una labrador. Ahora voy a citas y le agendo una vacuna para la próxima semana. Fíjense que el dueño se llenó solo: eso lo trajo el servicio de citas preguntándole al otro servicio, aquí en la nube.
>
> Si pongo otra cita a la misma hora, no me deja. Y la confirmo.

*(Cambia a Git Bash.)*

> **[Diap. 17]** Y para no quedarnos solo con lo que se ve en pantalla, corremos las pruebas automáticas contra la nube:

*(Copiar el comando de abajo y pegarlo en Git Bash, dentro de la carpeta del proyecto. No es un link: no hacer clic.)*

`bash pruebas-api.sh https://clientes-mascotas-service-production.up.railway.app https://citas-service-production-c4b9c25c.up.railway.app`

> *(Señalar la última línea.)* Son 29 pruebas: clientes, duplicados, mascotas, citas, horarios cruzados, fechas pasadas y estados inválidos. Ahí dice "29 correctas, 0 fallidas". Mi compañero les explica cómo está montado esto.

**Tiempos de la demo:** health de los servicios 0:20 · cliente y DNI repetido 0:30 · mascota y cita 0:35 · cita cruzada y confirmar 0:20 · pruebas 0:30.

## Persona 6: diagrama físico, logs, costos y cierre (2:30) · diapositivas 18 a 20

*(Antes: railway.com abierto en otra pestaña con el proyecto d-mascota, con la sesión iniciada.)*

> **[Diap. 18]** Lo que acaban de ver corre así. El usuario entra por HTTPS a Railway, que reparte a cuatro contenedores Docker: el frontend con nginx, los dos microservicios Spring Boot y MySQL con su volumen. Los servicios hablan con MySQL por una red privada y citas le pregunta a clientes por HTTPS. Las claves de la base van como variables de entorno, no en el código.

*(Cambia a Railway.)*

> Aquí está el proyecto en Railway: estos son los cuatro contenedores. *(Clic en citas-service, Deployments, View logs, pestaña HTTP Logs.)* Y estos son los logs de citas: aquí aparecen las peticiones que acabamos de hacer, el POST de la cita con su código y su tiempo.

*(Vuelve a la presentación.)*

> **[Diap. 19]** ¿Y cuánto cuesta? Medimos el consumo real en Railway: entre los cuatro servicios usan casi 1 GB de memoria, que es lo que más pesa. Con sus tarifas sale cerca de 11 dólares al mes en el plan Hobby.
>
> **[Diap. 20]** Lo siguiente sería un servicio de notificaciones para avisarle al dueño cuando confirman su cita, un login de verdad con JWT, porque el de ahora es de demostración, y un API Gateway. Eso es D Mascota. Gracias, ¿alguna pregunta?

**Tiempos:** diagrama 0:40 · Railway y logs 0:40 · costos 0:30 · cierre 0:25 · margen 0:15.

## Plan B: si el profesor pide verlo en local

No está en los 10 minutos; solo si lo piden.

1. MySQL encendido en `localhost:3306` (usuario root). Las bases y las tablas se crean solas.
2. Doble clic en `levantar.bat`, en la carpeta del proyecto. Se abren dos ventanas negras, una por microservicio, con sus logs. Esperar a que digan `Tomcat started on port 8081` y `8082`; luego se abre la página sola.
3. Entrar con admin / 1234 y registrar un cliente y una cita.
4. Pruebas en local, en Git Bash: `bash pruebas-api.sh` (sin URLs usa localhost). Debe decir 29 correctas, 0 fallidas.

Frase: "Es el mismo código; en local cada servicio corre en su puerto, 8081 y 8082, con MySQL de la laptop, y en la nube cada uno corre en su contenedor."

## Direcciones para mostrar en la nube

Si se abre la dirección sola de un microservicio, muestra su nombre, que está en línea y la lista de sus endpoints. Para ver datos, abrir con la ruta completa.

| Qué se muestra | Dirección |
|---|---|
| Presentación de clientes-mascotas (nombre y endpoints) | https://clientes-mascotas-service-production.up.railway.app |
| Presentación de citas (nombre y endpoints) | https://citas-service-production-c4b9c25c.up.railway.app |
| Página del sistema (admin / 1234) | https://frontend-production-3f5b7e1d.up.railway.app |
| clientes-mascotas está vivo (`{"status":"UP"}`) | https://clientes-mascotas-service-production.up.railway.app/actuator/health |
| Lista de clientes (JSON) | https://clientes-mascotas-service-production.up.railway.app/api/clientes |
| citas está vivo (`{"status":"UP"}`) | https://citas-service-production-c4b9c25c.up.railway.app/actuator/health |
| Lista de citas (JSON) | https://citas-service-production-c4b9c25c.up.railway.app/api/citas |

Si el profesor pide ver un microservicio, abrir su `/actuator/health` y luego su `/api/...`. Frase: "Es una API REST: en la raíz dice qué endpoints tiene, los datos están en /api y el frontend los consume."

## Si preguntan

| Pregunta | Quién | Respuesta corta |
|---|---|---|
| ¿Por qué una base de datos por servicio? | Persona 2 | Cada servicio es dueño de sus datos; se puede cambiar o escalar sin romper al otro. |
| ¿Qué pasa si se cae clientes-mascotas? | Persona 4 | Citas responde un error 503 con mensaje claro y no guarda nada. |
| ¿Cómo evitan citas cruzadas? | Persona 4 | Antes de guardar revisa si ya hay una cita no cancelada a esa hora. |
| ¿Cómo se comunican los servicios? | Persona 4 | Por HTTP, con REST. |
| ¿De dónde sale el costo? | Persona 6 | Del consumo medido con `railway metrics` y las tarifas oficiales de Railway (US$ 10 por GB de RAM al mes). |
| ¿Qué problemas tuvieron al subirlo a la nube? | Persona 6 | Railway asigna su propio puerto (lo hicimos configurable con `PORT`); el frontend apuntaba a localhost (lo resolvimos con `config.js`); las claves no podían ir en el código (variables de entorno); y una construcción falló porque Maven Central bloqueó tantas descargas (se redesplegó). Detalle en `Problemas_Despliegue_Cloud.pdf`. |
| ¿El login es seguro? | Persona 6 | No, es de demostración. Lo siguiente sería autenticación con JWT. |

## Antes de entrar

- [ ] Las tres pestañas de la nube abiertas y probadas 10 minutos antes (la primera carga puede tardar unos segundos): health de clientes, health de citas y la página con la sesión iniciada.
- [ ] railway.com abierto con la sesión iniciada en el proyecto d-mascota.
- [ ] Git Bash abierto en la carpeta del proyecto con el comando de pruebas de la nube listo para pegar.
- [ ] Un DNI y un correo nuevos anotados para la demo.
- [ ] Zoom del navegador al 125% para que se lea desde atrás.
- [ ] Por si piden local (plan B): MySQL encendido y `levantar.bat` probado antes.
- [ ] Un ensayo completo con cronómetro: si se pasan, recorten la cita cruzada de la demo.
