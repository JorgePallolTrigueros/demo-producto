# demo-producto · Catálogo de la tienda

Servicio de productos, categorías, galería e inventario en Java 17 y Spring Boot 3.5.16. Forma parte del ejercicio de microservicios con [demo-shoping](https://github.com/JorgePallolTrigueros/demo-shoping), [demo-notification](https://github.com/JorgePallolTrigueros/demo-notification) y [demo-user](https://github.com/JorgePallolTrigueros/demo-user).

## Probar la tienda en el navegador

Abre [demo/index.html](demo/index.html) desde una copia local. Elige productos, activa la campaña de Huerta y abre la cesta para ver el ahorro, el subtotal y el IVA del ejercicio. La simulación reserva unidades, actualiza el stock y muestra un recibo ficticio. En Pedidos de prueba puedes consultar los diez últimos recibos. Los importes se conservan aunque cambie la campaña. Se reinicia al recargar la página. No conecta a la API, cobra ni pide datos personales.

## Ejecutar la API

Con JDK 17 o 21, desde la raíz en PowerShell, ejecuta en orden los siguientes comandos. El proyecto fija Gradle 8.14.9 y el SHA-256 de su distribución. La primera compilación requiere conexión a Internet.

```powershell
.\gradlew.bat test bootJar
java -jar build/libs/demo-producto-0.1.0.jar
```

En Linux y macOS sustituye `.\gradlew.bat` por `./gradlew`. Abre [el catálogo](http://127.0.0.1:8080/v1/product/) o la [documentación interactiva](http://127.0.0.1:8080/swagger-ui/index.html). Por defecto el servidor escucha en la interfaz local y crea una base H2 independiente con seis productos. El catálogo temporal se pierde al salir. El perfil de demostración no envía mensajes ni consulta las campañas externas.

| Operación | Ruta | Comportamiento |
| --- | --- | --- |
| GET, POST, PATCH | `/v1/category/` | Listar, crear y editar categorías. Los nombres ya existentes devuelven 409 al crear. |
| GET, DELETE | `/v1/category/{id}` | Consultar o borrar una categoría vacía. Si contiene productos devuelve 409. |
| GET, POST, PATCH | `/v1/product/` | Listar, crear y editar productos. PATCH recibe la ficha completa con su identificador. |
| GET, DELETE | `/v1/product/{id}` | Consultar o retirar un producto. |
| PATCH | `/v1/product/reduce-stock/product-id/{id}/quantity/{cantidad}` | Descontar unidades enteras positivas. Devuelve false si no hay existencias suficientes. |
| POST | `/v1/product/img/product/{id}` | Adjuntar un PNG o JPEG mediante el campo multipart `file`. |

Para probar el alta con la categoría de muestra Huerta, envía este cuerpo JSON al POST de productos.

```json
{"name":"Manzana","description":"Bolsa de 1 kg","price":3.25,"category":"Huerta","quantity":20}
```

## Integración opcional

Usa `--spring.profiles.active=externo` solo en una red privada y con una base de pruebas preparada. El perfil externo valida la estructura existente de MySQL sin modificarla. No combines los perfiles. Usa un gestor de secretos o variables de entorno.

- Define `DB_URL`, `DB_USER` y `DB_PASSWORD`. Se necesitan las tablas `category`, `product` y `gallery`. La categoría se identifica mediante texto, el producto mediante un entero largo y la cantidad en unidades enteras no negativas. Revisa antes las cantidades antiguas nulas o fraccionarias.
- Define `SERVICE_KEY` con un valor aleatorio de al menos 32 caracteres compartido solo entre servidores de confianza. Las escrituras y las consultas con `user_id` exigen la cabecera `X-Service-Key` en este perfil. El catálogo sin personalizar sigue siendo de lectura pública. La autorización del cliente final corresponde a la capa de acceso de la tienda. No incluyas esa clave en el navegador.
- Configura `ACTIVEMQ_URL`, `ACTIVEMQ_USER` y `ACTIVEMQ_PASSWORD`. Al quedar diez unidades o menos tras una reducción, se intenta avisar a `product.low-stock.queue` después de confirmar el cambio. Puedes ajustar `PRODUCT_LOW_STOCK_QUEUE`. El envío es de mejor esfuerzo y no tiene reintento persistente.
- `CAMPAIGN_URL` indica el servidor de notificaciones, por defecto `http://127.0.0.1:8082`. Las consultas personalizadas suman los descuentos activos aplicables hasta el 100 % y redondean el precio unitario a céntimos. Si el servicio no responde, la consulta personalizada devuelve 503. Usa HTTPS para conexiones entre equipos.
- `CORS_ORIGIN` permite un origen concreto para desarrollo. Las imágenes se decodifican y vuelven a guardar como PNG de nombre aleatorio en `IMAGE_DIR`, por defecto `catalog-images`. Se admiten hasta 4 MiB por fichero, ocho millones de píxeles y 4096 por eje. Usa un directorio dedicado. Los archivos persisten en disco aunque la demo se reinicie. Las rutas antiguas de imágenes requieren revisión y reimportación, ya que el servidor solo sirve las nuevas imágenes procesadas.

## Alcance de las pruebas

Las pruebas cubren respuestas HTTP, validación, lectura de imágenes, edición de categorías, descuentos, permisos y dos intentos concurrentes de comprar la última unidad. Se han verificado el JAR y la API en local con H2. Queda por probar el conjunto con MySQL y el broker reales. Sustituye las credenciales de revisiones anteriores si siguen activas.
