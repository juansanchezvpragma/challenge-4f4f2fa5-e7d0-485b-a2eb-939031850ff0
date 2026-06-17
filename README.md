# Implementación de prácticas de TDD y BDD en un sistema de gestión de pedidos

Una empresa de comercio electrónico necesita mejorar la calidad de su sistema de gestión de pedidos mediante la implementación de prácticas de Test Driven Development (TDD) y Behavior Driven Development (BDD). El objetivo es asegurar que el sistema sea robusto, mantenible y que cumpla con las expectativas de los usuarios. El sistema debe permitir la creación, modificación y cancelación de pedidos, así como la gestión de inventario.

## Informacion General

| Campo | Valor |
|-------|-------|
| **Tema** | TDD BDD Testing |
| **Nivel** | junior-l2 |
| **Tipo** | practical |
| **Tiempo estimado** | 4-6 horas |

## Fases del Reto

### Fase 0: Configuración del Proyecto

**Objetivo:** Obtener el proyecto base funcional enviando el Código Base a un asistente de IA, que lo analizará, corregirá errores y generará un ZIP listo para usar.

**Tiempo estimado:** 15-30 minutos

**Instrucciones:**

- Asegúrate de tener instalado para ejecutar el proyecto: JDK 17+, Maven 3.9+, IDE con soporte Java.
- Copia todo el contenido del campo **Código Base** de este reto — incluyendo el texto de instrucciones que aparece al inicio.
- Abre un asistente de IA (Claude en claude.ai, ChatGPT o Gemini — se recomienda Claude), pega el contenido copiado en el chat y envíalo.
- El asistente analizará los archivos, corregirá errores y generará un archivo ZIP descargable. Descárgalo y extráelo en la carpeta donde quieras trabajar.
- Ejecuta `mvn compile` en la raíz. Si no hay errores, estás listo.

**Entregable:** El proyecto compila/arranca sin errores.

<details>
<summary>Pistas de conocimiento</summary>

- Copia el Código Base completo incluyendo el texto de instrucciones al inicio — esas instrucciones le indican al asistente exactamente qué hacer con los archivos.
- Si el asistente no genera el ZIP automáticamente al terminar el análisis, escríbele: "genera el ZIP ahora".
- Si el proyecto tiene errores al arrancar, comparte el mensaje de error con el mismo asistente para que lo corrija.

</details>

### Fase 1: Definición de requisitos y escritura de pruebas

**Objetivo:** Definir los requisitos del sistema y escribir pruebas que guíen el desarrollo.

**Tiempo estimado:** 1 hora

**Instrucciones:**

- Identifica los principales requisitos funcionales del sistema de gestión de pedidos.
- Escribe pruebas que describan el comportamiento esperado del sistema para cada requisito.
- Asegúrate de que las pruebas cubran tanto los casos de éxito como los casos de error.

**Entregable:** Un conjunto de pruebas escritas que describen el comportamiento esperado del sistema.

<details>
<summary>Pistas de conocimiento</summary>

- Piensa en cómo describirías el comportamiento del sistema a un no técnico.
- Recuerda que las pruebas deben ser claras, concisas y descriptivas.

</details>

### Fase 2: Desarrollo guiado por pruebas

**Objetivo:** Implementar las funcionalidades del sistema guiado por las pruebas escritas en la fase anterior.

**Tiempo estimado:** 2 horas

**Instrucciones:**

- Implementa las funcionalidades del sistema de manera que las pruebas escritas en la fase anterior pasen.
- Asegúrate de que el código sea limpio, mantenible y siga las mejores prácticas de TDD y BDD.

**Entregable:** Un sistema funcional que pasa todas las pruebas escritas en la fase anterior.

<details>
<summary>Pistas de conocimiento</summary>

- Recuerda que el objetivo de TDD es escribir las pruebas antes del código.
- Piensa en cómo puedes hacer que tu código sea más mantenible y legible.

</details>

### Fase 3: Refactorización y optimización

**Objetivo:** Refactorizar y optimizar el código para mejorar la calidad y el rendimiento del sistema.

**Tiempo estimado:** 1 hora

**Instrucciones:**

- Revisa el código implementado y busca oportunidades de refactorización y optimización.
- Aplica patrones de diseño y mejores prácticas para mejorar la calidad y el rendimiento del sistema.
- Asegúrate de que las pruebas siguen pasando después de la refactorización.

**Entregable:** Un sistema refactorizado y optimizado que pasa todas las pruebas.

<details>
<summary>Pistas de conocimiento</summary>

- Piensa en cómo puedes mejorar la legibilidad y mantenibilidad del código.
- Recuerda que la refactorización no debe cambiar el comportamiento del sistema.

</details>

## Dimensiones Evaluadas

- **queEs**: ¿Qué es Test Driven Development (TDD) y cómo se aplica en este reto?
- **paraQueSirve**: ¿Para qué sirve escribir pruebas antes del código en TDD?
- **comoSeUsa**: ¿Cómo se usa Behavior Driven Development (BDD) para describir el comportamiento del sistema?
- **erroresComunes**: ¿Qué errores comunes se pueden cometer al aplicar TDD y BDD?
- **queDecisionesImplica**: ¿Qué decisiones implica la refactorización y optimización del código?

## Criterios de Evaluacion

- Definición de requisitos y escritura de pruebas.
- Implementación guiada por pruebas.
- Refactorización y optimización del código.

---

*Reto generado automaticamente por Challenge Generator - Pragma*
