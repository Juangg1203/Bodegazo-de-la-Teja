package com.bodegazo.ferreteria.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * TEMPORAL: diagnostico de despliegue. Si la variable DIAG_HILOS=true,
 * escribe en el log cada 60 s la pila de los hilos que atienden
 * peticiones HTTP, para ver donde se quedan trabados en Render.
 */
@Component
@Lazy(false)
public class DiagnosticoHilos {

    private static final Logger log = LoggerFactory.getLogger(DiagnosticoHilos.class);

    @EventListener(ApplicationReadyEvent.class)
    public void iniciar() {
        if (!"true".equalsIgnoreCase(System.getenv("DIAG_HILOS"))) {
            return;
        }
        Thread t = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(60_000);
                } catch (InterruptedException e) {
                    return;
                }
                StringBuilder sb = new StringBuilder("DIAG hilos:\n");
                for (Map.Entry<Thread, StackTraceElement[]> e : Thread.getAllStackTraces().entrySet()) {
                    Thread h = e.getKey();
                    if (!h.getName().contains("exec") && !h.getName().contains("main")) {
                        continue;
                    }
                    StackTraceElement[] pila = e.getValue();
                    if (pila.length == 0 || pila[0].getClassName().contains("Unsafe")
                            && h.getState() == Thread.State.WAITING) {
                        continue;
                    }
                    sb.append("== ").append(h.getName()).append(' ').append(h.getState()).append('\n');
                    for (int i = 0; i < Math.min(pila.length, 45); i++) {
                        sb.append("   at ").append(pila[i]).append('\n');
                    }
                }
                log.warn(sb.toString());
            }
        }, "diag-hilos");
        t.setDaemon(true);
        t.start();
    }
}
