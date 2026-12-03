# DSD — Sistemas distribuidos

Prácticas de **Desarrollo de Sistemas Distribuidos** (UGR): RPC, Thrift, RMI
con réplicas y una aplicación domótica con Node.js, MongoDB y Socket.IO.

## Prácticas

| Directorio | Contenido | Tecnologías |
|---|---|---|
| [`p2-rpc`](p2-rpc/) | Calculadora remota con RPC de Sun/ONC | `rpcgen`, C, `tirpc` |
| [`p2-thrift`](p2-thrift/) | La misma calculadora con Apache Thrift en C++ y Python | Thrift |
| [`p3-rmi`](p3-rmi/) | RMI: ejemplo simple, multihilo y sistema de donaciones replicado | Java RMI |
| [`p4-node-mongo`](p4-node-mongo/) | Domótica: sensores, eventos, Socket.IO y bot de Telegram | Node.js, MongoDB |

Las memorias están en [`docs/`](docs/).

## P2 — RPC y Thrift

### RPC (ONC)

```bash
cd p2-rpc
make            # genera calculadora.h/_clnt.c/_svc.c/_xdr.c y compila
./calculadora_server &
./calculadora_client
```

El interfaz `calculadora.x` define operaciones escalares y suma de vectores.

### Thrift

```bash
cd p2-thrift/P2_thrift_pyhton
make            # thrift -gen py + copia cliente/servidor al directorio generado
python3 servidor.py &
python3 cliente.py
```

La versión C++ está en `P2_thrift_c++/` y se compila con su `makefile`.

## P3 — Java RMI

Cada subdirectorio incluye un `info.txt` con los comandos exactos:

- `simple/`: servidor/cliente mínimo.
- `multi_hebra/`: cliente multihilo.
- `donaciones/`: sistema con réplicas, token y operaciones globales
  (ranking, consulta distribuida).

```bash
cd p3-rmi/donaciones
javac *.java
rmiregistry &
java -cp . -Djava.rmi.server.hostname=localhost \
     -Djava.security.policy=server.policy Servidor 3
# en otra terminal
java -cp . -Djava.security.policy=server.policy Cliente
```

## P4 — Domótica con Node.js + MongoDB

```bash
cd p4-node-mongo
npm install
# MongoDB debe escuchar en localhost:27017
node src/domotico.js
```

Abre `http://localhost:8080` para ver el panel. El sistema registra eventos en
la base de datos `domotica` y permite enviar alertas por Telegram.

### Variables de entorno

Ni el token del bot ni la API del tiempo están en el código:

```bash
TELEGRAM_TOKEN="123456:ABC..." \
OPENWEATHER_API_KEY="tu_api_key" \
node src/domotico.js
```

Sin `TELEGRAM_TOKEN` el bot se desactiva y el resto de la aplicación sigue
funcionando. Sin `OPENWEATHER_API_KEY`, el módulo del tiempo devuelve un error
controlado.

## Créditos

Prácticas de **DSD**, Universidad de Granada. Implementación de servicios,
clientes, réplicas y aplicación domótica: **Andrés Hurtado Morón**.

## Licencia

MIT para el código. Las memorias son documentación académica. Consulta
[LICENSE](LICENSE).
