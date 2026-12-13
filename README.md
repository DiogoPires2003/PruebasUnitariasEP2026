# Práctica Diseño y Pruebas Unitarias — Supervisar tratamiento

Ingeniería de Software, curso 2025/2026. El enunciado está en [`docs/EnunciadoPractica-Testing.pdf`](docs/EnunciadoPractica-Testing.pdf).

## Estructura

```
src/main/java/
├── data/                 Clases valor (HealthCardID, ...)
├── services/             Servicios externos (HealthNationalService, MedicalAppointmentsScheduling)
└── medicalconsultation/  Clases del caso de uso y controlador ConsultationTerminal
src/test/java/
├── data/
├── services/
└── medicalconsultation/
```

Proyecto Maven con JUnit 5 (Java 17).
