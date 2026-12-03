// src/domotico.js
import http from 'node:http';
import { readFile } from 'node:fs';
import { join } from 'node:path';
import { Server } from 'socket.io';
import { MongoClient } from 'mongodb';
import { getWeather } from './weather.js'; // Api para obtener el tiempo de openweather 
import TelegramBot from 'node-telegram-bot-api'; //Api para usar el bot de telegram en Node.js


const httpServer = http.createServer((request, response) => {
    let { url } = request;
    if (url === '/' || url === '/domotico.html' || url === '/sensor.html') {
        if (url === '/') url = '/domotico.html';
        const filename = join(process.cwd(), url);

        readFile(filename, (err, data) => {
            if (!err) {
                response.writeHead(200, { 'Content-Type': 'text/html; charset=utf-8' });
                response.write(data);
            } else {
                response.writeHead(500, { "Content-Type": "text/plain" });
                response.write(`Error en la lectura del fichero: ${url}`);
            }
            response.end();
        });
    } else {
        console.log('Peticion invalida: ' + url);
        response.writeHead(404, { 'Content-Type': 'text/plain' });
        response.write('404 Not Found\n');
        response.end();
    }
});

MongoClient.connect('mongodb://localhost:27017/').then((client) => {

    const db = client.db('domotica');

    const eventos = db.collection('eventos');

    const estado = {
        medidas: { temperatura: null, luminosidad: 500, humedad: null, presion: null, lluvia: null }, // Siempre presentes
        persiana: 'abierta',
        ac: 'apagado',
        ventanas: 'cerradas',
    };

    const io = new Server(httpServer);

    // Inicializa el estado del tiempo
    estado.weather = { temp: null, desc: '', icon: '', humedad: null, presion: null, lluvia: null };

    // Función para actualizar el tiempo cada minuto
    function actualizarWeather() {
        getWeather((err, info) => {
            if (!err && info) {
                estado.weather = info;
                // Actualiza el valor del sensor de temperatura con la temperatura exterior
                estado.medidas.temperatura = info.temp;
                estado.medidas.humedad = info.humedad;
                estado.medidas.presion = info.presion;
                estado.medidas.lluvia = info.lluvia_detectada ? 'Sí' : 'No';
                io.emit('estado_inicial', estado); // Notifica a todos los clientes

                aplicarLogicaAgente(null, null, estado, io, eventos);
            }
        });
    }
    actualizarWeather();
    setInterval(actualizarWeather, 60000); // cada minuto

    io.on('connection', (socket) => {

        socket.emit('estado_inicial', estado);

        // Verificar condiciones de alarma al conectar
        aplicarLogicaAgente(null, null, estado, io, eventos);

        // Handler para actualizar el estado de los sensores manualmente
        socket.on('actuar', async ({ dispositivo, accion }) => {
            if (dispositivo === 'persiana') {
                estado.persiana = accion;
            } else if (dispositivo === 'ac') {
                estado.ac = accion;
            } else if (dispositivo === 'ventanas') {
                estado.ventanas = accion;
            }
            
            io.emit('estado_actuador', { dispositivo, accion });
            // Guardar el evento en la base de datos
            await eventos.insertOne({ tipo: `actuador_${dispositivo}`, valor: accion, timestamp: new Date() });
            await aplicarLogicaAgente(dispositivo, accion, estado, io, eventos); // Llamamos a la función de lógica del agente para que actúe segun los cambios
        });

        // Historial de eventos
        socket.on('get_historico', async () => {
            const historico = await eventos.find({}).sort({ timestamp: 1 }).toArray();
            socket.emit('historico', historico);
        });

        // borrar histórico
        socket.on('borrar_historico', async () => {
            await eventos.deleteMany({});
            socket.emit('historico', []);
            io.emit('historico', []); // Notifica a todos para refrescar
        });

        // Introducir una nueva medida
        socket.on('nueva_medida', async ({ tipo, valor }) => {
            estado.medidas[tipo] = valor;

            const evento = {
                tipo,
                valor,
                timestamp: new Date(),
            };
            await eventos.insertOne(evento);

            io.emit('medida_actualizada', evento);
            io.emit('estado_inicial', estado); // Emitir el estado actualizado a todos
            await aplicarLogicaAgente(tipo, valor, estado, io, eventos); //LLamamos a la función de lógica del agente para que actúe segun los cambios
        });

        // Nuevo: añadir sensor dinámico
        socket.on('nuevo_sensor', ({ tipo }) => {
            if (!(tipo in estado.medidas)) {
                estado.medidas[tipo] = null;
                io.emit('estado_inicial', estado); // Notifica a todos los clientes
            }
        });

        socket.on('actuar', ({ dispositivo, accion }) => {
            estado[dispositivo] = accion;
            io.emit('estado_actuador', { dispositivo, accion });
        });
       
    });

    httpServer.listen(8080, () => {
        console.log('Servidor iniciado en http://localhost:8080');
    });
})
.catch(console.error);


async function aplicarLogicaAgente(tipo, valor, estado, io, eventos) {

    // Si el A/C está encendido y las ventanas abiertas, mandamos alerta y lo apagamos
    if (estado.ventanas === 'abiertas' && estado.ac === 'encendido') {
        const msg = '¡Alerta! Las ventanas están abiertas y el A/C está encendido.';
        io.emit('alarma', msg);
        enviarAlertaTelegram(msg);
        await eventos.insertOne({ tipo: 'alarma', valor: msg, timestamp: new Date() });
    }
    // Si las ventanas están abiertas y está lloviendo o nevando mandamos una alerta y las cerramos automaticamente
    if (estado.ventanas === 'abiertas' && (estado.medidas.lluvia === 'Rain' || estado.medidas.lluvia === 'Snow')) {
        const msg = '¡Alerta! Las ventanas están abiertas y está lloviendo.';
        io.emit('alarma', msg);
        estado.ventanas = 'cerradas';
        // Emitimos el estado actualizado de las ventanas
        io.emit('estado_actuador', { dispositivo: 'ventanas', accion: 'cerradas' });
        enviarAlertaTelegram(msg);
        await eventos.insertOne({ tipo: 'alarma', valor: msg, timestamp: new Date() });
    }
    // Si el A/C está encendido y la persiana está abierta, mandamos una alerta
    if (estado.ac === 'encendido' && estado.persiana === 'abierta') {
        const msg = '¡Alerta! El A/C está encendido y la persiana está abierta.';
        io.emit('alarma', msg);
        enviarAlertaTelegram(msg);
        await eventos.insertOne({ tipo: 'alarma', valor: msg, timestamp: new Date() });
    }
    // Si la luminosidad es alta y la persiana esta abierta, cerramos la persiana automáticamente
    if (tipo === 'luminosidad' && valor > 700 && estado.persiana === 'abierta') {
        estado.persiana = 'cerrada';
        io.emit('estado_actuador', { dispositivo: 'persiana', accion: 'cerrada' });
        const msg = 'Luminosidad alta. Persiana cerrada automáticamente.';
        io.emit('alarma', msg);
        enviarAlertaTelegram(msg);
        await eventos.insertOne({ tipo: 'alarma', valor: msg, timestamp: new Date() });
    }
    // Si la temperatura es baja apagamos el aire acondicionado
    if (tipo === 'temperatura' && valor < 20 && estado.ac === 'encendido') {
        estado.ac = 'apagado';
        io.emit('estado_actuador', { dispositivo: 'ac', accion: 'apagado' });
        const msg = 'Temperatura baja. A/C apagado automáticamente.';
        io.emit('alarma', msg);
        enviarAlertaTelegram(msg);
        await eventos.insertOne({ tipo: 'alarma', valor: msg, timestamp: new Date() });
        // Si la temperatura es alta encendemos el aire acondicionado
    } else if (tipo === 'temperatura' && valor > 26 && estado.ac === 'apagado') {
        estado.ac = 'encendido';
        io.emit('estado_actuador', { dispositivo: 'ac', accion: 'encendido' });
        const msg = 'Temperatura alta. A/C encendido automáticamente.';
        io.emit('alarma', msg);
        enviarAlertaTelegram(msg);
        await eventos.insertOne({ tipo: 'alarma', valor: msg, timestamp: new Date() });
    }
}


// --- AMPLIACIÓN : BOT DE TELEGRAM PARA ENVIAR ALERTAS ---

// El token se configura por variable de entorno para no versionarlo.
// Ejemplo: TELEGRAM_TOKEN="123456:ABC..." node src/domotico.js
const token = process.env.TELEGRAM_TOKEN || null;

let bot = null;
let chatId = null; // Guardaremos aquí el ID del usuario de Telegram

if (token) {
    bot = new TelegramBot(token, { polling: true });

    bot.onText(/\/echo (.+)/, (msg, match) => {
        const chatIdMsg = msg.chat.id;
        const resp = match[1];
        bot.sendMessage(chatIdMsg, resp);
    });

    bot.on('message', (msg) => {
        chatId = msg.chat.id; // Guardamos el chatId del primer usuario que hable con el bot
        bot.sendMessage(chatId, 'Estás conectado. Recibirás las alarmas del sistema domótico.');
    });
} else {
    console.warn('TELEGRAM_TOKEN no definido: el bot de Telegram está desactivado.');
}

// Función para pasarle el mensaje al bot de Telegram
function enviarAlertaTelegram(msg) {
    if (bot && chatId) {
        bot.sendMessage(chatId, msg);
    }
}