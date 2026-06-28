# MiniMarket Plus - Semana 6

## Pruebas Unitarias con JUnit 5 + Mockito + JaCoCo

### Descripcion
Sistema backend de gestion para un Minimarket con pruebas unitarias implementadas para las entidades: Producto, Inventario, Usuario y Venta.

### Tecnologias
- Java 17
- Spring Boot 3.4.1
- JUnit 5
- Mockito
- JaCoCo
- H2 (base de datos en memoria)

### Ejecutar pruebas
```bash
mvn test
```

### Ver reporte de cobertura JaCoCo
```bash
mvn test
# El reporte se genera en: target/site/jacoco/index.html
```

### Estructura del proyecto
```
src/
  main/java/com/minimarket/
    model/         - Entidades: Producto, Inventario, Usuario, Venta
    repository/    - Repositorios JPA
    service/       - Logica de negocio con validacion de roles
  test/java/com/minimarket/
    ProductoServiceTest.java   - 5 pruebas
    InventarioServiceTest.java - 6 pruebas
    UsuarioServiceTest.java    - 6 pruebas
    VentaServiceTest.java      - 6 pruebas
```

### Resultado de pruebas
```
Tests run: 23, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```
