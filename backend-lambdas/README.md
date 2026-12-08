# Maskoteka – Backend AWS

Repositorio organizado de las funciones Lambda del backend de Maskoteka.

## Arquitectura

Android (Jetpack Compose) → Amazon API Gateway → AWS Lambda → Amazon DynamoDB

## Estructura

```text
Maskoteka_Backend/
├── README.md
└── lambdas/
    ├── usuarios/
    ├── mascotas/
    ├── servicios/
    ├── disponibilidad/
    ├── citas/
    └── pagos/
```

## Inventario de funciones

### Usuarios (6)
| Archivo | Función |
|---|---|
| `funUsuarioRegistrar.py` | Registrar un usuario |
| `funUsuarioListar.py` | Listar usuarios |
| `funUsuarioObtener.py` | Obtener un usuario por ID |
| `funUsuarioLogin.py` | Validar inicio de sesión |
| `funUsuarioActualizar.py` | Actualizar datos de un usuario |
| `funUsuarioEliminar.py` | Eliminar un usuario |

### Mascotas (5)
| Archivo | Función |
|---|---|
| `funMascotaRegistrar.py` | Registrar una mascota |
| `funMascotaListar.py` | Listar mascotas |
| `funMascotaObtener.py` | Obtener una mascota por ID |
| `funMascotaActualizar.py` | Actualizar datos de una mascota |
| `funMascotaEliminar.py` | Eliminar una mascota |

### Servicios (2)
| Archivo | Función |
|---|---|
| `funServicioListar.py` | Listar servicios |
| `funServicioObtener.py` | Obtener un servicio por ID |

### Disponibilidad (2)
| Archivo | Función |
|---|---|
| `funDisponibilidadListar.py` | Listar disponibilidad |
| `funDisponibilidadObtener.py` | Obtener disponibilidad por ID |

### Citas (5)
| Archivo | Función |
|---|---|
| `funCitaRegistrar.py` | Registrar una cita |
| `funCitaListar.py` | Listar citas |
| `funCitaObtener.py` | Obtener una cita por ID |
| `funCitaCancelar.py` | Cancelar una cita |
| `funCitaReprogramar.py` | Reprogramar una cita |

### Pagos (3)
| Archivo | Función |
|---|---|
| `funPagoRegistrar.py` | Registrar un pago |
| `funPagoListar.py` | Listar pagos |
| `funPagoObtener.py` | Obtener un pago por ID |

**Total: 23 funciones Lambda.**

## Tablas DynamoDB identificadas en el código

- `usuarios`
- `mascotas`
- `servicios`
- `disponibilidad`
- `citas`
- `pagos`


