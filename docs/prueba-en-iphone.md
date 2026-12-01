# Prueba en iPhone real

Lo que el simulador no puede probar. Unos 10 minutos, con la build de TestFlight, antes de dar por buena una versión.

1. [ ] Entrar con **Google**; cerrar sesión; entrar con **Apple** (probar también "Ocultar mi correo").
2. [ ] Crear una suscripción compartida escribiendo el monto a mano; aparece en Firestore, en `users/{uid}`.
3. [ ] Cerrar sesión y volver a entrar: los datos regresan.
4. [ ] Cobrar por **WhatsApp**: abre el chat con el mensaje, el monto y el alias correctos.
5. [ ] Cambiar la **foto** de perfil y editar el alias; siguen ahí al reabrir la app.
6. [ ] **Exportar** el CSV y abrirlo en Archivos o Excel.
7. [ ] Permitir y, en otra instalación, negar las notificaciones: la app sigue igual.
8. [ ] Modo avión: abrir, crear y editar; al volver la red, se sincroniza.
9. [ ] Recorrer las pestañas y el onboarding mirando saltos, esperas o parpadeos.
10. [ ] **Eliminar la cuenta**: desaparece de Authentication y de `users/{uid}`.
