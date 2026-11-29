# Retorna — backend de cambios y devoluciones

API de **Retorna**, el sistema que decide y traza los cambios y devoluciones del canal en línea
de **Lumbre**, una tienda de moda ficticia. Recibe la solicitud del cliente, la pasa por un motor
de 30 reglas (R01–R30), guarda por qué se aprobó o se rechazó y alimenta un tablero de
indicadores y un modelo dinámico y financiero del flujo de cambios.

**Stack:** Java 21 · Spring Boot · MySQL · Flyway · arquitectura limpia (el dominio no conoce
Spring ni JDBC).

Frontend: [retorna-frontend](https://github.com/JosephParedesk/retorna-frontend).

## Correr

Requiere Java 21+ y un MySQL local con una base vacía llamada `retorna` (Flyway crea el
esquema). La contraseña no está en el repositorio: pásala por la variable `DB_PASSWORD`.

PowerShell:

```powershell
$env:DB_PASSWORD='tu_clave'; .\mvnw.cmd spring-boot:run
```

bash:

```bash
DB_PASSWORD=tu_clave ./mvnw spring-boot:run
```

Queda en `http://localhost:8080`. El frontend lo alcanza por el proxy de Vite, así que basta
con `npm run dev` en `retorna-frontend`.

Pruebas del motor de reglas (no tocan la base):

```bash
./mvnw test
```

## Capas

```
domain/          núcleo. Cero dependencias de framework.
  model/           entidades y objetos de valor del MER
  reglas/          motor de reglas (Tabla 3, R01–R30) y políticas publicadas
  modelo/          modelo dinámico y financiero de la sección 3
  port/            interfaces que el dominio necesita del exterior
application/     casos de uso. Orquestan dominio y puertos, nada más.
infrastructure/  adaptadores: JDBC contra MySQL, ensamblado de beans
web/             controladores MVC y DTOs de entrada/salida
```

La dependencia apunta siempre hacia adentro: `web → application → domain`, e
`infrastructure → domain` implementando sus puertos. Cambiar de motor de base de datos se
resuelve en `infrastructure/persistence` sin tocar reglas ni casos de uso.

### El motor de reglas

Sigue el diagrama de clases de la sección 4.3. Dos familias:

- `ReglaElegibilidad` — puede rechazar la solicitud. El motor se detiene en la primera
  incumplida, así que el motivo de rechazo siempre es uno y es trazable.
- `CondicionAprobacion` — no rechaza; fija modalidad, costo de envío y notas de una
  solicitud ya aprobada.

El orden se declara en un solo lugar, `infrastructure/config/ReglasConfig`. Importa dos
veces: las exclusiones absolutas van primero para que el motivo de rechazo sea el más
específico, y la cobertura geográfica corre antes que el costo de envío porque puede
degradar la modalidad y con ella la tarifa.

Cada evaluación se guarda en `evaluacion_regla`: qué regla se aplicó, si la solicitud la
superó y con qué nota. Es el "módulo de reglas" de la sección 5, y hace que la fila
guardada explique por sí sola la decisión.

**Lo que el cliente declara y lo que resuelve el servidor.** El formulario solo manda
estado físico, etiqueta, soporte, motivo, modalidad y ciudad. Categoría, precio, stock,
cambios previos, días transcurridos y campañas vigentes se leen de la base: si llegaran del
navegador, decidirían la aprobación desde el navegador.

## Migraciones

Flyway, en `src/main/resources/db/migration`:

| Versión | Qué hace |
|---|---|
| `V1` | Esquema original del MER, tal como ya existía |
| `V2` | Atributos comerciales del catálogo, stock por variante, veredicto y traza |
| `V3` | Datos maestros: motivos, estados, política de ventana, tiendas, bodega, cliente demo |
| `V4` | Catálogo Brisa (20 referencias) y sus variantes |

Como la base ya existía antes de Flyway, `baseline-on-migrate` marca `V1` como línea base y
solo aplica de `V2` en adelante. Sobre una base vacía se aplican todas.

## API

| Método | Ruta | Qué hace |
|---|---|---|
| `GET` | `/api/catalogo` | Catálogo con variantes y stock |
| `POST` | `/api/pedidos` | Registra un pedido. Acepta `fecha` pasada para probar el vencimiento de la ventana |
| `GET` | `/api/pedidos` | Pedidos del cliente con sus solicitudes y la traza de reglas |
| `POST` | `/api/solicitudes` | Evalúa y persiste una solicitud de cambio |
| `POST` | `/api/solicitudes/{id}/inspeccion` | Registra la inspección de bodega y su movimiento de inventario (R30) |
| `GET` | `/api/indicadores` | Tabla 6, calculada sobre las transacciones reales |
| `GET` | `/api/reglas` | Reglas vigentes, publicadas por el motor |
| `POST` | `/api/simulacion` | Modelo dinámico y financiero de la sección 3 |

## Supuestos

Los valores publicados por Lumbre (ventanas, costos de envío, ciudades con tienda) están en
`domain/reglas/PoliticaCambios`. Los supuestos académicos (τ, ρ, L, v, m) son parámetros de
entrada de `/api/simulacion` y no están fijados en el código.

El modelo dinámico cierra tres cosas que el documento no fija: la reposición R(t) iguala las
ventas del día, el vencimiento E(t) saca del poder del cliente la cohorte que no solicitó
cambio, y la recepción G(t) llega dos días después de la aprobación.
