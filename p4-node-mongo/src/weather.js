// src/weather.js
// Módulo para obtener el tiempo actual de internet usando OpenWeatherMap
// Necesitas una API key gratuita de https://openweathermap.org/api

import https from 'https';

const API_KEY = process.env.OPENWEATHER_API_KEY || null;
const lat = 37.18; //Coordenadas de Granada
const lon = -3.60;

export function getWeather(callback) {
  if (!API_KEY) {
    callback(new Error('OPENWEATHER_API_KEY no definida'));
    return;
  }

  //lang es para español y units metric para grados centígrados
  const url = `https://api.openweathermap.org/data/2.5/weather?lat=${lat}&lon=${lon}&appid=${API_KEY}&lang={es}&units=metric`;
  https.get(url, (res) => {
    let data = '';
    res.on('data', (chunk) => data += chunk);
    res.on('end', () => {
      try {
        
        const json = JSON.parse(data);
        const mainWeather = json.weather[0].main; // Ej: "Rain", "Clear", etc. 
        const info = {
          temp: json.main.temp, //Temperatura actual
          desc: json.weather[0].description, //Descripcion del tiempo
          //Ejemplo: "clear sky", "few clouds", "broken clouds", "shower rain", "rain", "thunderstorm", "snow", "mist"
          icon: json.weather[0].icon, //Icono del tiempo
          humedad: json.main.humidity, //Humedad
          presion: json.main.pressure, //Presion atmosferica
          lluvia: mainWeather, //Rain, Snow, etc.
          lluvia_detectada: mainWeather === 'Rain' || mainWeather === 'Drizzle' || mainWeather === 'Thunderstorm'|| mainWeather === 'Snow', //Si esta lloviendo o nevando
    
        };
        callback(null, info);
      } catch (e) {
        callback(e);
      }
    });
  }).on('error', (err) => callback(err));
}
