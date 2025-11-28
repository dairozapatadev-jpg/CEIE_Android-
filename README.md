# App Deportes

Aplicación Android que recomienda actividades deportivas basadas en el pronóstico del clima de los próximos 7 días.

## Características

- ✅ Recomendaciones automáticas de deportes para cada día de la semana (Lunes a Domingo)
- ✅ Porcentaje de idealidad para cada recomendación
- ✅ Actualización automática cada hora
- ✅ Interfaz moderna con Material Design 3
- ✅ Basado en condiciones climáticas reales (temperatura, viento, humedad, condiciones)

## Configuración

### 1. Obtener API Key de OpenWeatherMap

1. Visita https://openweathermap.org/api
2. Crea una cuenta gratuita
3. Obtén tu API Key desde el dashboard
4. Abre el archivo `app/src/main/java/com/example/deportes/data/api/ApiClient.kt`
5. Reemplaza `YOUR_API_KEY_HERE` con tu API key:

```kotlin
const val API_KEY = "b5d11386c53416595f640dfa8de15744"

```

### 2. Cambiar la ciudad (Opcional)

Por defecto, la app usa "Madrid". Para cambiar la ciudad, modifica el valor en `SportsViewModel.kt`:

```kotlin
val city: String = "Pasto"
```

## Deportes Soportados

La aplicación recomienda entre los siguientes deportes según las condiciones climáticas:

- 🏃 Correr
- 🚴 Ciclismo
- 🏊 Natación
- 🎾 Tenis
- ⚽ Fútbol
- 🏀 Baloncesto
- 🧘 Yoga
- 🥾 Senderismo

## Cómo funciona

La aplicación analiza:
- **Temperatura**: Ideal para cada deporte
- **Condiciones climáticas**: Lluvia, sol, nubes, etc.
- **Velocidad del viento**: Afecta deportes al aire libre
- **Humedad**: Importante para comodidad

Cada deporte recibe un porcentaje de idealidad (0-100%) basado en estas condiciones.

## Nota

Si no configuras la API key, la aplicación mostrará datos de ejemplo para que puedas probar la interfaz.

## Requisitos

- Android 7.0 (API 24) o superior
- Conexión a Internet

=======
# CEIE_Android-
>>>>>>> 5e9ea2aca1ffc94e42fc20edab6287e1b746428f
