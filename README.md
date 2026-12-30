# Kata 3 - Consumo de un servicio web y serialización JSON

## Objetivo

En esta práctica se construye un cliente Java que consulta un servicio HTTP. El programa pide un Pokémon por su id de la Pokédex a PokéAPI, convierte la respuesta JSON en un objeto Pokemon y lo muestra con formato. Después reúne varios Pokémon en un informe y lo guarda en un fichero JSON.

La idea principal es que cada pieza haga una sola cosa: una hace la petición, otra convierte el JSON, otra prepara el informe y otra lo escribe. Así se puede cambiar el servicio sin tocar la presentación, o cambiar la biblioteca JSON sin tocar la petición.

## Vídeo explicativo

PENDIENTE: enlace al vídeo (máximo 7 minutos)

## Servicio utilizado

Se usa PokéAPI (https://pokeapi.co/docs/v2), una API pública y gratuita que no necesita clave ni registro. No hay que arrancar nada: basta con tener conexión a Internet.

- URL base: https://pokeapi.co/api/v2
- Endpoint: GET /pokemon/{id}, con el número de la Pokédex

La petición se puede comprobar en el navegador con https://pokeapi.co/api/v2/pokemon/143

La URL base está en un solo sitio, la constante BASE_URL de Main. Para usar otro servidor con el mismo formato solo hay que cambiar esa línea. El destino del informe está también en Main, en la constante REPORT_PATH.

## Dependencias y versión de JDK

- JDK 27
- Maven, que gestiona la compilación a través del pom.xml
- IntelliJ IDEA Community
- Gson 2.14.0, para leer y escribir el JSON. Maven la descarga sola

HttpClient viene incluido en Java, así que no necesita ninguna dependencia.

## Cómo compilar y ejecutar

1. Abrir la carpeta del proyecto en IntelliJ IDEA.
2. Esperar a que IntelliJ cargue el proyecto Maven y descargue Gson.
3. Abrir src/main/java/software/ulpgc/Main.java.
4. Ejecutar con Shift + F10 o con el botón verde que aparece junto al método main.

Al terminar, en la carpeta del proyecto aparecen dos ficheros: report.json, con los datos de la web, y example_report.json, con los datos de ejemplo. No se suben al repositorio, porque se generan en cada ejecución.

## Estructura

```
kata3/
├── pom.xml
├── README.md
├── .gitignore
└── src/main/
    ├── java/software/ulpgc/
    │   ├── domain/
    │   │   └── Pokemon.java
    │   ├── application/
    │   │   ├── PokemonService.java
    │   │   ├── PokemonReport.java
    │   │   ├── PokemonReportCreator.java
    │   │   └── ReportWriter.java
    │   ├── infrastructure/
    │   │   ├── dto/
    │   │   │   ├── PokemonDto.java
    │   │   │   ├── TypeSlotDto.java
    │   │   │   ├── TypeDto.java
    │   │   │   ├── AbilitySlotDto.java
    │   │   │   └── AbilityDto.java
    │   │   ├── HttpPokemonService.java
    │   │   ├── GsonPokemonParser.java
    │   │   └── GsonReportWriter.java
    │   └── Main.java
    └── resources/
        ├── example_143.json
        ├── example_94.json
        └── expected_report.json
```

### Clases

- Pokemon: record con el nombre, el id de la Pokédex, los tipos, las habilidades, la altura y el peso. No sabe de dónde salieron sus datos.
- PokemonService: interfaz que expresa lo que necesita la aplicación, un Pokémon a partir de su id. Es el puerto de servicio.
- HttpPokemonService: implementa PokemonService haciendo la petición con HttpClient. Es el adaptador HTTP.
- PokemonDto, TypeSlotDto, TypeDto, AbilitySlotDto y AbilityDto: records con la misma forma que el JSON de PokéAPI. Solo sirven para que Gson los rellene.
- GsonPokemonParser: convierte el JSON en un PokemonDto con fromJson y después crea el Pokemon a partir de él.
- PokemonReport: record con la forma del fichero de salida: los nombres, los tipos sin repetir y el total de Pokémon.
- PokemonReportCreator: la transformación. Recibe una lista de Pokemon y devuelve un PokemonReport.
- ReportWriter: interfaz de escritura. Su método write() recibe el informe.
- GsonReportWriter: implementa ReportWriter. Convierte el informe a JSON con Gson y lo guarda en un fichero UTF-8.
- Main: contiene la URL base y el destino del informe, conecta las piezas y muestra los resultados.

### Decisiones de diseño

- Main muestra los datos a través de la interfaz PokemonService. Solo nombra HttpPokemonService al crearlo.
- HttpPokemonService recibe la URL base y el parser por el constructor, así que se puede probar con otra URL sin modificar la clase.
- HttpPokemonService no imprime nada: devuelve un Pokemon o lanza una excepción, y Main decide cómo mostrarlo.
- GsonPokemonParser recibe el texto ya descargado y no sabe que viene de Internet.
- HttpClient solo aparece en HttpPokemonService. Tiene un tiempo de espera de 10 segundos, tanto para conectar como para recibir la respuesta.
- El código de estado se comprueba antes de convertir el cuerpo. Un código distinto de 200, un fallo de conexión, un tiempo de espera agotado y un JSON no válido dan cada uno un mensaje distinto.
- PokemonReportCreator trabaja solo con objetos Java. No sabe de HTTP, de Gson ni de ficheros, así que se puede probar con una entrada conocida.
- GsonReportWriter recibe el destino por el constructor.
- Gson solo aparece en infrastructure.
- En el JSON, cada tipo y cada habilidad es un objeto con el nombre dentro de otro objeto. Los DTO copian esa forma y el parser saca solo el nombre, y por eso Pokemon guarda dos listas de textos.
- Los DTO están separados de Pokemon para que un cambio en el JSON de la web no obligue a cambiar el dominio.
- La salida del programa, los mensajes de error y los comentarios están en inglés, igual que los nombres del código.
- PokéAPI da la altura en decímetros y el peso en hectogramos. El parser pasa la altura a centímetros, para que siga siendo un número entero, y Main pasa el peso a kilos al mostrarlo.

## Ejemplo de entrada y salida

Parte de la respuesta de GET /pokemon/143 que usa el programa (example_143.json):

```json
{
  "id": 143,
  "name": "snorlax",
  "height": 21,
  "weight": 4600,
  "types": [ { "slot": 1, "type": { "name": "normal" } } ],
  "abilities": [
    { "slot": 1, "ability": { "name": "immunity" } },
    { "slot": 2, "ability": { "name": "thick-fat" } },
    { "slot": 3, "ability": { "name": "gluttony" } }
  ]
}
```

Y de GET /pokemon/94 (example_94.json):

```json
{
  "id": 94,
  "name": "gengar",
  "height": 15,
  "weight": 405,
  "types": [
    { "slot": 1, "type": { "name": "ghost" } },
    { "slot": 2, "type": { "name": "poison" } }
  ],
  "abilities": [ { "slot": 1, "ability": { "name": "cursed-body" } } ]
}
```

Informe generado con los dos (expected_report.json):

```json
{"names":["snorlax","gengar"],"types":["normal","ghost","poison"],"total":2}
```

- names: los nombres, en el orden en que se piden.
- types: los tipos de todos ellos. Si un tipo se repite, solo aparece una vez.
- total: cuántos Pokémon hay en el informe.

## Verificación

Main ejecuta estas pruebas seguidas:

| Prueba | Qué demuestra | Resultado esperado |
| --- | --- | --- |
| Pokémon with one type | La respuesta se convierte en un objeto y se muestra | Datos de snorlax |
| Pokémon with two types | Se leen todos los tipos | Datos de gengar, con ghost y poison |
| Nonexistent Pokémon | Se controla un código HTTP de error, con un id que no existe | Error: The service responded with code 404 |
| Response with another format | Se controla una respuesta que no es un Pokémon | Error: The service response does not have the expected format |
| Service unavailable | Se controla que nadie responda, usando otra URL base | Error: Could not connect to the service |
| Report from known responses | Con una entrada conocida, el fichero generado es igual que expected_report.json. No usa la red | OK: matches the expected report |
| Report from the service | El mismo informe, con los datos de la web | OK: matches the expected report |

La respuesta con otro formato no se pide a la web: Main usa una implementación de PokemonService que le da al parser un JSON vacío.

Salida esperada al ejecutar Main:

```
--- Pokémon with one type ---
Name: snorlax
Pokédex ID: 143
Types: normal
Abilities: immunity, thick-fat, gluttony
Height: 210 cm
Weight: 460.0 kg
--- Pokémon with two types ---
Name: gengar
Pokédex ID: 94
Types: ghost, poison
Abilities: cursed-body
Height: 150 cm
Weight: 40.5 kg
--- Nonexistent Pokémon ---
Error: The service responded with code 404
--- Response with another format ---
Error: The service response does not have the expected format
--- Service unavailable ---
Error: Could not connect to the service
--- Report from known responses ---
example_report.json: {"names":["snorlax","gengar"],"types":["normal","ghost","poison"],"total":2}
OK: matches the expected report
--- Report from the service ---
report.json: {"names":["snorlax","gengar"],"types":["normal","ghost","poison"],"total":2}
OK: matches the expected report
```

El tiempo de espera no está en Main. Para comprobarlo, se cambia Duration.ofSeconds(10) por Duration.ofMillis(1) en HttpPokemonService y se ejecuta Main: las consultas a la web muestran "Error: The service took too long to respond".

## Flujo Git y GitHub

Se sigue el mismo flujo que en las katas anteriores:

- master: versión final que funciona.
- develop: rama donde se trabaja. Solo se pasa a master cuando todo funciona.
- repetition-1, repetition-2, repetition-3: una rama por repetición, creada al terminarla, con el estado del código en ese momento.

Los commits de cada repetición empiezan por su número (por ejemplo, "Repetition 1: ...").

El .gitignore excluye la carpeta .idea y lo que genera la compilación (target, out, .class y .jar).

## Repeticiones de la kata

Cada repetición mantiene la misma estructura: interfaz, puerto de servicio, adaptador HTTP, parser y modelo de datos.

- Repetición 1 (26/12/2026): consulta de un Pokémon por su nombre en PokéAPI, con respuesta JSON.
- Repetición 2 (27/12/2026): misma consulta y misma salida. La variación está en el parser: en la repetición 1 sacaba los campos del JSON uno a uno con JsonObject, y en esta usa fromJson con DTO.
- Repetición 3 (28/12/2026): se mantiene el parser con DTO. La variación está en la consulta, que ahora se hace por id en vez de por nombre, y en la salida, que muestra también el id y las habilidades.

## Uso de IA

He usado Claude (Anthropic) como apoyo en esta repetición. Esto es lo que ha hecho la IA:

- Escribió la clase Main y este README.
- Propuso usar PokéAPI.
- Revisó el código y señaló fallos
