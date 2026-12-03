# Albrimon — Contexto para la exposición

> **Tu taller, en equilibrio.**
> Aplicación Android para diseñadores de moda y costureros independientes.
> Universidad Politécnica de Chiapas · Análisis y Diseño
> Alumnas: María Elizabeth Velázquez Escobar (253463) · Brisa Rosario Nuñez Cruz (253421)

---

## 1. Contexto del proyecto

**Albrimon** es una app Android que reúne en un solo lugar el trabajo de un diseñador de moda con sus clientes: sus medidas, las prendas en proceso, los retazos de tela sobrantes y el costo de cada prenda.

Tiene dos tipos de usuario:

| Rol | Qué hace en la app |
|---|---|
| **Diseñador** | Administra clientes, proyectos, retazos, plan de corte y costos. Control total. |
| **Cliente** | Consulta los proyectos vinculados a su cuenta (vista de solo lectura). |

### Módulos principales

- **Clientes:** alta, lista y detalle con medidas corporales (busto, cintura, cadera y largo, en cm).
- **Proyectos:** una prenda con cliente, fecha de entrega, estado y piezas de patronaje (nombre, ancho y alto).
- **Retazos (materiales):** inventario de telas sobrantes con foto desde cámara o galería.
- **Plan de corte:** acomoda las piezas de un proyecto sobre los retazos disponibles.
- **Costos:** materiales, mano de obra, imprevistos e IVA.
- **Ficha técnica en PDF y vínculo por QR:** el PDF se comparte desde el selector del sistema; el QR vincula la cuenta del cliente con su ficha.

---

## 2. Problemática

Los diseñadores y costureros de taller pequeño trabajan con información **dispersa**:

- **Medidas** en cuadernos o en fotos de hojas; se pierden o se mezclan entre clientes.
- **Fechas de entrega** en mensajes de WhatsApp; se cruzan pedidos.
- **Costos** calculados a mano en la calculadora del celular; se olvidan los imprevistos y el IVA.
- **Telas sobrantes** guardadas en cajas y bolsas sin inventario; se compra de más porque nadie sabe qué hay disponible.
- **Clientes sin visibilidad** del avance de su prenda; preguntan constantemente.

Evidencia: entrevista a la diseñadora María Yolanda Cruz Valdez, quien resumió su necesidad así: *tener en un solo lugar las medidas y las fechas de cada pedido, sin buscar en el cuaderno.*

### Diferenciador frente a la competencia

Se auditaron Tailo360, Textilo – Tailor Studio y Fabric Calc. Guardar medidas y llevar pedidos ya lo hacen todas; **ninguna combina inventario de retazos con foto y un plan de corte** que acomode las piezas de una prenda sobre esas telas. Ahí está el aporte propio de Albrimon.

---

## 3. Requerimientos fundamentales

### 3.1 Requerimientos funcionales

| ID | Requerimiento |
|---|---|
| RF-01 | Registro e inicio de sesión de usuarios, con dos roles (diseñador y cliente). |
| RF-02 | Alta, listado, búsqueda y detalle de clientes con medidas corporales en cm. |
| RF-03 | Alta, listado (con filtro por estado) y detalle de proyectos con fecha de entrega. |
| RF-04 | Gestión de piezas por proyecto (nombre, ancho, alto, opción «se puede girar al cortar»). |
| RF-05 | Inventario de retazos con foto (cámara o galería), tipo de tela, color, dimensiones y dirección de hilo/estampado. |
| RF-06 | Plan de corte: acomodar piezas sobre retazos, mostrar aprovechamiento, sobrante y piezas que no caben; aplicar el plan al inventario. |
| RF-07 | Calculadora de costos: materiales, mano de obra, imprevistos (5 %) e IVA (16 %). |
| RF-08 | Generar ficha técnica en PDF y compartirla con el selector del sistema. |
| RF-09 | Vincular la cuenta del cliente mediante código QR (generar y escanear). |
| RF-10 | Vista del cliente: consulta de sus proyectos vinculados. |

### 3.2 Requerimientos no funcionales

| ID | Requerimiento | Cómo se cumple |
|---|---|---|
| RNF-01 | **Usabilidad:** formularios cortos, teclado correcto, pocos toques. | Una lista y un formulario por tarea; inicio tipo tablero. |
| RNF-02 | **Estados claros:** nunca una pantalla en blanco. | Estados de carga, vacío y error (con Reintentar) en cada pantalla. |
| RNF-03 | **Accesibilidad:** contraste WCAG 2.1 y descripciones para lector de pantalla. | Contraste ≥ 4.5:1 en textos y 3:1 en bordes y controles; íconos y botones con descripción; áreas táctiles de 48 dp; encabezados y avisos anunciados por TalkBack; modo oscuro. |
| RNF-04 | **Privacidad y permisos mínimos.** | Cámara solo al pulsar el botón; PDF sin permisos de almacenamiento. |
| RNF-05 | **Tolerancia a red irregular.** | Espera hasta un minuto al servidor; mensaje de error con Reintentar. |
| RNF-06 | **Identidad visual:** cálida, elegante y legible. | Paleta beige, vino y dorado; tipografía serif para títulos y sans-serif para el texto. |
| RNF-07 | **Mantenibilidad:** poder cambiar la interfaz sin romper la lógica. | Arquitectura MVVM con flujo unidireccional de datos (UDF). |

---

## 4. Cómo la arquitectura soporta los requerimientos

Arquitectura **MVVM + UDF** (flujo unidireccional) organizada por capas y por pantalla:

```
com.albrimon.app
├── core/             di (Hilt), tema, componentes compartidos y utilidades
├── data/
│   ├── remote/       AlbrimonApi.kt (único servicio) y dto/ por entidad (DTO + mapper)
│   ├── local/        Room (retazos sin conexión), DataStore (sesión), fotos
│   ├── repository/   Implementaciones de los repositorios
│   └── file/         Generador de la ficha técnica en PDF
├── domain/
│   ├── model/        auth · client · project · scrap · cut · cost (un modelo por archivo)
│   ├── repository/   Contratos (interfaces) que usan los ViewModels
│   └── cut · cost    CutPlanner y CostCalculator (lógica pura, con pruebas)
├── presentation/     Una carpeta por pantalla: Screen + ViewModel + UiState
│   ├── auth/         login · register · welcome
│   ├── client/       list · detail · form
│   ├── project/      list · detail · form
│   ├── scrap/        list · form · plan
│   └── home · cost
└── navigation/       Routes.kt y AppNavGraph.kt
```

| Decisión de arquitectura | Requerimientos que soporta |
|---|---|
| `Screen` / `ViewModel` / `UiState` por pantalla | RNF-02 (estados carga/vacío/error), RNF-07 |
| La UI observa el `UiState` (StateFlow); los eventos suben al `ViewModel` | RNF-07, RNF-02 |
| Modelos de dominio separados de los DTOs; cada DTO tiene su mapper `toDomain()` | RNF-07: un cambio en el servidor no rompe la UI |
| Un único `AlbrimonApi` | RF-01…RF-10: un solo punto de acceso a la red |
| Interfaces en `domain/repository` con su implementación en `data/repository` | RNF-07: la UI no depende de Retrofit ni de Room |
| `domain/model/cut` + `CutPlanner` aislados | RF-06: la lógica del plan de corte (diferenciador) queda encapsulada y probada |
| `domain/model/client` aislado | RF-02, RF-09, RF-10 |
| `data/file/` para PDF | RF-08, RNF-04 |
| Room para retazos | RNF-05: el inventario se ve sin conexión |

La API (carpeta `backend/`) y su despliegue se describen en `backend/README.md` y `docs/DESPLIEGUE.md`.

---

## 5. Lo que sigue (trabajo futuro)

1. Notificaciones con recordatorios de fecha de entrega.
2. Incorporar las fuentes Playfair Display y Montserrat (hoy se usan las familias serif y sans-serif del sistema).
3. Reforzar la vista del cliente con el avance de su prenda.
4. Subir las fotos de retazos al servidor (hoy quedan en el dispositivo).
