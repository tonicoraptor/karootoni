# Toni Karoo (versión 0.1)

Extensión para el Hammerhead Karoo 2 con tres campos de datos nuevos:

| Campo | Qué muestra |
|---|---|
| W' kJ | W' que te queda, en kJ (modelo diferencial de Skiba) |
| W' % | Lo mismo, en porcentaje del total |
| Desacople % | Potencia/pulso de la primera mitad frente a la segunda. Sin los primeros 10 min y con un mínimo de 20 min de datos ("--" hasta entonces) |

Valores por defecto: CP 270 W, W' 19.000 J, calentamiento de 10 min. Se cambian desde la app "Toni Karoo" en el propio Karoo y se aplican al empezar la siguiente salida.

## 1. Compilar el APK en GitHub (sin instalar nada)

1. Crea un repositorio nuevo en GitHub (puede ser privado), por ejemplo `karoo-toni`.
2. Sube el contenido de esta carpeta. Desde la web: "Add file" > "Upload files" y arrastra todo, incluida la carpeta `.github`.
3. Ve a la pestaña "Actions". La compilación arranca sola y tarda unos 5 minutos.
4. Cuando termine, en "Releases" tendrás `toni-karoo.apk`.

Si la compilación falla, copia el error y pásamelo.

## 2. Instalar en el Karoo 2 (por cable)

1. En el ordenador, instala las platform-tools de Android (incluyen `adb`).
2. En el Karoo: Ajustes > Acerca de, pulsa 7 veces sobre el número de compilación para activar el modo desarrollador y luego activa la depuración USB.
3. Conecta el Karoo con un cable USB-C de datos y acepta el aviso en su pantalla.
4. Ejecuta `adb install toni-karoo.apk`.

## 3. Usarlo

En la app Karoo, edita un perfil de salida, añade una página y en los campos busca la categoría "Toni". Para entrenamientos estructurados, ponlos en la misma página que los campos nativos de entrenamiento (intervalo actual/total, tiempo restante del intervalo y del entrenamiento) y el pulso.

## Limitaciones de esta versión

- El W' arranca lleno al empezar cada salida y no recarga mientras está en pausa.
- El desacople se calcula sobre toda la salida, no sobre un bloque concreto. Úsalo en rodajes de Z2 continuos; en una salida con series no tiene sentido.
- Si el potenciómetro deja de enviar datos más de 3 s, cuenta como 0 W.
