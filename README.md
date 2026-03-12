# eventosYA 

**eventosYA** es una plataforma moderna de gestión y adquisición de entradas para eventos, desarrollada nativamente para Android utilizando las últimas tecnologías de Google. La aplicación ofrece una experiencia fluida, segura y escalable, dividida en tres niveles de acceso (Administrador, Staff y Usuario).

## Tecnologías Principales

*   **Lenguaje:** Kotlin.
*   **Interfaz de Usuario:** Jetpack Compose con **Material 3**.
*   **Arquitectura:** MVVM (Model-View-ViewModel) para una separación clara de responsabilidades.
*   **Backend:** 
    *   **Firebase Authentication:** Login con correo/contraseña y Google Sign-In (Credential Manager API).
    *   **Cloud Firestore:** Base de datos NoSQL en tiempo real para eventos, usuarios y tickets.
*   **Hardware & Herramientas:**
    *   **CameraX + Google ML Kit:** Escaneo de códigos QR de alto rendimiento.
    *   **DataStore Preferences:** Persistencia de ajustes del sistema (Tema, contraste).
    *   **ZXing:** Generación dinámica de códigos QR para boletos.
    *   **Google Wallet:** Preparado para integración con pases digitales.

---

##  Sistema de Roles

La aplicación adapta su interfaz automáticamente según el rol del usuario en Firestore:

### 1. Usuario Administrador (Gerente) 
*   **Gestión de Eventos:** Crear y editar eventos con descripciones detalladas, categorías y ubicaciones.
*   **Panel de Ventas:** Visualización de todos los tickets adquiridos en el sistema, identificando al comprador.
*   **Navegación Extendida:** Acceso a herramientas de gestión y botones de acción rápida (`+`).

### 2. Usuario Staff (Validador) 
*   **Escáner QR:** Interfaz optimizada de cámara para validar el ingreso en la puerta del evento.
*   **Seguridad Anti-Fraude:** Validación en tiempo real que garantiza que un ticket solo pueda ser usado **una sola vez**.
*   **Alertas Visuales:** Confirmación verde para accesos válidos y alertas rojas para tickets ya utilizados o falsos.

### 3. Usuario Común (Cliente) 
*   **Descubrimiento:** Exploración de eventos mediante tarjetas (Cards) modernas y adaptativas.
*   **Adquisición:** Proceso de "compra" simplificado con un solo clic.
*   **Boleto Digital:** Generación de un ticket personal con código QR único, similar a un pase de abordar.
*   **Google Wallet:** Opción para guardar el ticket en la billetera de Android.

---

##  Características Destacadas

*   **Navegación Adaptativa:** La app detecta el tamaño de la pantalla. Usa una **Barra Inferior** en móviles y un **Rail de Navegación** lateral en tablets.
*   **Diseño List-Detail:** En pantallas grandes, permite ver la lista de eventos y su detalle al mismo tiempo.
*   **Persistencia de Tema:** El usuario puede activar el **Color Dinámico (Android 12+)** o el **Alto Contraste**, y la app recordará su elección al reiniciar.
*   **UX Profesional:** Validaciones de formularios en tiempo real (inline), recuperación de contraseñas y transiciones animadas (`AnimatedContent`).
*   **Internacionalización:** Todos los textos están centralizados en `strings.xml` para facilitar traducciones.

---

##  Configuración del Desarrollador

Para ejecutar este proyecto, es necesario:
1.  Vincular un proyecto en **Firebase Console**.
2.  Habilitar **Authentication** (Email y Google) y **Firestore Database**.
3.  Registrar la huella digital **SHA-1** de depuración en Firebase.
4.  Descargar y colocar el archivo `google-services.json` en la carpeta `app/`.
5.  Configurar las reglas de Firestore para permitir el acceso según el rol del usuario.

---

**Desarrollado con para una gestión de eventos eficiente.**
