# Simulación de Logística de Camiones 🚛📦

Un proyecto de simulación de eventos discretos desarrollado en **Java**, que modela las operaciones logísticas de una empresa de distribución de mercancías. El sistema simula la gestión de una flota de 6 camiones, los procesos de carga, la generación de pedidos, el control de inventario, las entregas y el mantenimiento de vehículos durante jornadas operativas de 16 horas a lo largo de 30 días simulados.

El proyecto utiliza una arquitectura basada en una **Lista de Eventos Futuros (FEL)** para representar y analizar el comportamiento del sistema, permitiendo evaluar su rendimiento y comparar diferentes escenarios de mejora.

---

## 🛠️ Tecnologías Utilizadas

* **Java:** Lenguaje de programación utilizado para desarrollar el motor de simulación.
* **Java Collections Framework:** Uso de colas de prioridad y estructuras de datos para gestionar los eventos futuros.
* **Programación Orientada a Objetos (POO):** Organización del sistema mediante clases, modelos y controladores.
* **Generación de números pseudoaleatorios:** Distribuciones probabilísticas para representar los eventos y tiempos operativos.
* **Consola:** Visualización de eventos, resultados y reportes estadísticos.

---

## 🚛 Características del Sistema

* **Simulación de Eventos Discretos:** Implementación de una lista de eventos futuros (FEL) mediante colas de prioridad para procesar los acontecimientos en orden cronológico.

* **Gestión de Flota:** Simulación de 6 camiones con diferentes estados operativos: Disponible, Cargando, En Ruta y En Taller.

* **Sistema de Carga:** Administración de 2 muelles de carga con tiempos de servicio siguiendo una distribución triangular.

* **Generación de Pedidos:** Llegada de lotes mediante un proceso de Poisson, con cantidades de inventario determinadas por una distribución uniforme discreta.

* **Control de Inventario:** Implementación de una política de reorden (s, S), con punto de reorden de 60 unidades y nivel máximo de inventario de 200 unidades.

* **Gestión de Entregas:** Simulación de tiempos de viaje de ida y vuelta mediante distribuciones probabilísticas.

* **Mantenimiento y Averías:** Gestión de reparaciones mediante un taller con capacidad limitada a un mecánico y tiempos de reparación exponenciales.

* **Modo Traza (Verbose):** Visualización en consola de los primeros 50 eventos cronológicos para verificar la secuencia y los estados de los recursos.

* **Réplicas Estadísticas:** Ejecución de 25 réplicas independientes de 30 días simulados, utilizando semillas pseudoaleatorias controladas.

* **Análisis de Escenarios:** Comparación de dos alternativas de inversión:
  - **Escenario 1:** Incorporación de un tercer muelle de carga.
  - **Escenario 2:** Contratación de un segundo mecánico e implementación de mantenimiento preventivo para reducir las averías.

* **Reporte de Resultados:** Cálculo de medias y desviaciones estándar entre réplicas para evaluar:
  - Tiempo promedio de ciclo de los pedidos.
  - Utilización de los muelles de carga y del mecánico.
  - Nivel de servicio del inventario (stockouts).
  - Disponibilidad de la flota.
  - Comparación del rendimiento de los escenarios de mejora.

---

## 📁 Estructura del Proyecto

```text
CamionesSimulation/
├── .vscode/                       # Configuración de Visual Studio Code
├── bin/                           # Archivos compilados
│
├── src/
│   ├── controllers/               # Controladores y lógica de simulación
│   │   ├── SimulationController.java
│   │   ├── EventController.java
│   │   ├── InventoryController.java
│   │   ├── TruckController.java
│   │   └── MaintenanceController.java
│   │
│   ├── models/                    # Modelos y entidades del sistema
│   │   ├── Camion.java
│   │   ├── Pedido.java
│   │   ├── Inventario.java
│   │   ├── Muelle.java
│   │   ├── Mecanico.java
│   │   ├── Evento.java
│   │   └── TipoEvento.java
│   │
│   ├── simulation/                # Motor y configuración de simulación
│   │   ├── FutureEventList.java
│   │   ├── RandomDistributions.java
│   │   └── SimulationConfig.java
│   │
│   ├── reports/                   # Estadísticas y reportes
│   │   ├── Statistics.java
│   │   └── ReportGenerator.java
│   │
│   └── Main.java                  # Clase principal
│
└── README.md                      # Documentación del proyecto
```

---

**Nota:** La estructura de carpetas y los nombres de las clases son una propuesta de organización basada en los requerimientos del proyecto. Se pueden ajustar según la implementación definitiva.