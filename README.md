# Club Deportivo, app para Android

App para la administración de un club que necesitaba ordenar el registro de socios, las cuotas y las visitas. Trabajo grupal de la Tecnicatura Superior en Desarrollo de Software (IFTS 29), 2026.

| Validación del alta | Comprobante | Vencimientos |
|---|---|---|
| ![Alta de socio con aviso de nombre vacío](docs/imagenes/alta-validacion.png) | ![Comprobante de pago de la cuota](docs/imagenes/comprobante.png) | ![Listado de socios que vencen hoy](docs/imagenes/vencimientos.png) |

## Qué hace
- Ingreso con usuario y contraseña.
- Alta de socios, con carnet en pantalla.
- Registro de visitas de no socios, por actividad y horario.
- Cobro de la cuota mensual o del pase diario, con comprobante en pantalla.
- Listado de deudores y de socios que vencen hoy.

## Reglas
- No se puede dar de alta a un socio sin apto físico.
- El DNI lleva 7 u 8 números y no se puede repetir.
- La primera cuota vence un mes después del alta.
- No se puede cobrar dos veces la misma cuota ni la misma visita.

## Cómo está hecha
- Kotlin, con vistas XML y Material Components.
- SQLite con `SQLiteOpenHelper`: tablas relacionadas con claves foráneas, transacciones y consultas con parámetros.
- Android 9 (API 28) en adelante.

## Cómo probarla
1. Abrir la carpeta en Android Studio.
2. Ejecutarla en un emulador o en un teléfono.
3. Entrar con el usuario de prueba: `admin` / `1234`.

La app carga personas ficticias para probar los listados.

## Pruebas
Quince casos de prueba manuales, hechos por el grupo y documentados con capturas: [resultados](docs/pruebas_tercera_entrega/resultados.md).

## Mi parte
Diseño inicial, diagramas, conexión a la base de datos e interfaz.

## Qué mejoraría
- Generar la cuota siguiente después de cada pago.
- Programar la impresión: hoy el botón solo muestra un aviso.
- Guardar las contraseñas cifradas: hoy están como texto, porque es un trabajo de práctica.
- Sumar pruebas automáticas.
- Repartir en clases más chicas el acceso a la base de datos.
