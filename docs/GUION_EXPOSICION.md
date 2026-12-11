# Guion de exposición: D Mascota (10 minutos, 6 personas)

Cada persona habla más o menos 1 minuto y medio. Léanlo dos o tres veces y después díganlo con sus palabras; leído suena a robot.

| # | Tema | Tiempo |
|---|---|---|
| 1 | El problema y la idea | 1:30 |
| 2 | Arquitectura de microservicios | 1:30 |
| 3 | Servicio de clientes y mascotas | 1:30 |
| 4 | Servicio de citas | 1:30 |
| 5 | Demo en local | 2:00 |
| 6 | Demo en la nube y cierre | 2:00 |

---

## Persona 1: el problema y la idea (1:30)

> Buenas noches, profesor, compañeros. Nosotros hicimos D Mascota.
>
> La idea salió de algo que pasa en cualquier veterinaria de barrio. Llegas con tu perro a sacar cita y la recepcionista abre un cuaderno o se pone a buscar en el WhatsApp qué horas quedan. A veces dan dos citas a la misma hora y no tienen ni el teléfono del dueño a la mano.
>
> D Mascota sirve para registrar a los clientes, a sus mascotas y agendar citas sin que se crucen los horarios.
>
> Lo hicimos con microservicios. Mi compañero les explica cómo está armado.

## Persona 2: arquitectura (1:30)

> Gracias. En vez de una sola aplicación que hace todo, la partimos en dos servicios:
>
> - clientes-mascotas-service, en el puerto 8081, que maneja dueños y mascotas.
> - citas-service, en el puerto 8082, que maneja las citas.
>
> Cada uno tiene su propia base de datos en MySQL y no comparten tablas. Si uno necesita un dato del otro, se lo pide por su API.
>
> ¿La ventaja? Si se cae citas, igual puedes registrar clientes. Y si un día hay mucha demanda de citas, escalas solo ese servicio.
>
> Está hecho en Java 21 con Spring Boot, y cada servicio tiene su Dockerfile para correr igual en la laptop y en la nube. El frontend es una página web sencilla en HTML y JavaScript.

## Persona 3: clientes y mascotas (1:30)

> Este servicio guarda a los dueños, con DNI, nombre, teléfono y correo, y a sus mascotas. Un dueño puede tener varias mascotas.
>
> Tiene endpoints REST para registrar y listar clientes, registrar mascotas y ver las mascotas de cada dueño.
>
> Lo que más cuidamos fueron las validaciones. No deja registrar dos clientes con el mismo DNI ni el mismo correo. Si falta un dato o el correo está mal escrito, lo rechaza. Y si quieres registrar una mascota para un dueño que no existe, te avisa.
>
> Todos los errores vuelven con un mensaje en español, y la página los muestra tal cual para que la recepcionista entienda qué pasó.

## Persona 4: citas (1:30)

> Este servicio agenda las citas: mascota, fecha y hora, motivo, veterinario y estado. El estado puede ser pendiente, confirmada, atendida o cancelada.
>
> Lo interesante es que citas no tiene la tabla de mascotas. Cuando creas una cita, le pregunta al otro servicio por HTTP si esa mascota existe, y de ahí saca quién es el dueño. Si el otro servicio está caído, responde un error claro en vez de romperse.
>
> Además tiene sus reglas: no acepta dos citas a la misma hora, no deja agendar en una fecha que ya pasó y solo acepta los cuatro estados válidos.
>
> Ahora sí, véanlo funcionando.

## Persona 5: demo en local (2:00)

*(Antes de empezar: MySQL encendido y `levantar.bat` ya ejecutado, con las dos ventanas negras abiertas.)*

> Primero lo corremos en la laptop. Con `levantar.bat` se levantan los dos servicios y se abre la página.
>
> *(Entra con admin / 1234.)*
>
> Registro un cliente… listo, aparece en la tabla. Si intento registrarlo otra vez con el mismo DNI, me dice "Ya existe un cliente con ese DNI".
>
> Le agrego una mascota, Luna, una labrador. Ahora voy a citas y le agendo una vacuna para la próxima semana. Fíjense que el dueño se llenó solo: eso lo trajo el servicio de citas preguntándole al otro servicio.
>
> Si pongo otra cita a la misma hora, no me deja. Si pongo una fecha pasada, tampoco. Y cambio el estado a confirmada.
>
> Y para no quedarnos solo con lo que se ve en pantalla, corremos las pruebas automáticas. En Git Bash, dentro de la carpeta del proyecto:
>
> `bash pruebas-api.sh`
>
> *(Esperar unos segundos y señalar la última línea.)*
>
> Son 29 pruebas: clientes, duplicados, mascotas, citas, horarios cruzados, fechas pasadas, estados inválidos. Ahí dice "29 correctas, 0 fallidas".
>
> Eso es en local. Ahora mi compañero les muestra lo mismo en la nube.

## Persona 6: demo en la nube y cierre (2:00)

*(Tener abierta la URL del frontend en Railway.)*

> Esto que ven ya no está en la laptop. Está en Railway: cada servicio corre en su propio contenedor a partir de su Dockerfile, y Railway también nos da la base MySQL. Las claves de la base no están en el código, van como variables de entorno.
>
> *(Registra rápido un cliente y una cita en la página de la nube.)*
>
> Y el mismo script de pruebas lo podemos correr contra la nube, solo cambiando las direcciones:
>
> `bash pruebas-api.sh https://clientes-mascotas-service-production.up.railway.app https://citas-service-production-c4b9c25c.up.railway.app`
>
> *(Señalar el resultado: 29 correctas, 0 fallidas.)*
>
> Las mismas 29 pruebas, ahora en la nube, y pasan todas. En el PDF les dejamos el detalle de cada prueba.
>
> Lo siguiente sería agregar un servicio de notificaciones para avisarle al dueño cuando confirman su cita, la base de datos ya está diseñada, y un login de verdad, porque el de ahora es de demostración.
>
> Eso es D Mascota. Gracias, ¿alguna pregunta?

---

## Si preguntan

| Pregunta | Quién | Respuesta corta |
|---|---|---|
| ¿Por qué una base de datos por servicio? | Persona 2 | Cada servicio es dueño de sus datos; se pueden cambiar o escalar sin romper al otro. |
| ¿Qué pasa si se cae clientes-mascotas? | Persona 4 | Citas responde un error 503 con mensaje claro y no guarda nada. |
| ¿Cómo evitan citas cruzadas? | Persona 4 | Antes de guardar revisa si ya hay una cita no cancelada a esa hora. |
| ¿Cómo se comunican los servicios? | Persona 4 | Por HTTP, con REST. |
| ¿El login es seguro? | Persona 6 | No, es de demostración. Lo siguiente sería autenticación con JWT. |

## Antes de entrar

- [ ] `levantar.bat` corriendo y probado 10 minutos antes.
- [ ] La URL de la nube abierta en otra pestaña y probada (la primera carga puede tardar unos segundos).
- [ ] Un DNI y correo nuevos anotados para cada demo (local y nube).
- [ ] Zoom del navegador al 125% para que se lea desde atrás.
