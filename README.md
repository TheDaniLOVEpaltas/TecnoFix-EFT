# TecnoFix - Sistema de Gestión de Órdenes de Servicio

Aplicación de escritorio desarrollada en **JavaFX** con arquitectura **MVC** y persistencia en **MySQL** (patrón DAO) para la evaluación final transversal (EFT) de la asignatura **DSY1102**.

## Integrantes
- Gaspar Anavalon
- Daniel Quiroz

## Tecnologías utilizadas
- Java & JavaFX
- Maven
- MySQL (JDBC / DAO)
- Git & GitHub

## Estructura del proyecto
- `src/main/java/cl/duoc/tecnofix/`
  - `conexion/`: configuración de conexión a MySQL (`ConexionBD.java`).
  - `model/`: entidades del dominio y lógica POO.
  - `dao/`: acceso a datos y manejo de persistencia.
  - `repository/`: capa intermedia de gestión de órdenes.
  - `controller/`: controladores JavaFX (MVC).
- `src/main/resources/cl/duoc/tecnofix/`: vistas FXML y estilos CSS.
- `scripts/`: script de base de datos (`tecnofix_eft_mysql.sql`) y modelo entidad-relación (`MER_TecnoFix.txt`).

## Cómo ejecutar el proyecto
1. Iniciar el servicio de **MySQL** (ej. XAMPP).
2. Importar y ejecutar `scripts/tecnofix_eft_mysql.sql` en phpMyAdmin o MySQL Workbench.
3. Verificar usuario y contraseña en `ConexionBD.java`.
4. Abrir `TecnoFix_EFT_App` en IntelliJ IDEA, cargar dependencias de Maven y ejecutar la clase `Launcher`.