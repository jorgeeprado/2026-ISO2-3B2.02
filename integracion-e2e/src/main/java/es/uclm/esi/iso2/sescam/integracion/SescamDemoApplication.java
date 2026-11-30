package es.uclm.esi.iso2.sescam.integracion;

import es.uclm.esi.iso2.sescam.frontend.ui.SescamWebPortalServer;

import java.util.Arrays;

/**
 * Punto de entrada ejecutable real del sistema SESCAM (Cliente + 7 Módulos Backend cableados en memoria).
 * Soporta ejecución interactiva en navegador ({@code --port=8080}) o verificación rápida ({@code --smoke}).
 */
public final class SescamDemoApplication {

    private SescamDemoApplication() {
    }

    public static void main(String[] args) throws Exception {
        boolean smokeMode = Arrays.asList(args).contains("--smoke");
        int port = 8080;
        for (String arg : args) {
            if (arg.startsWith("--port=")) {
                port = Integer.parseInt(arg.substring("--port=".length()));
            }
        }

        SescamApplicationBootstrap bootstrap = new SescamApplicationBootstrap().seedDemoData();
        SescamWebPortalServer portal = new SescamWebPortalServer(bootstrap.getGateway());
        int activePort = portal.start(smokeMode ? 0 : port);
        String url = "http://127.0.0.1:" + activePort;

        if (smokeMode) {
            System.out.println("SESCAM Demo Portal arrancado correctamente en modo humo: " + url);
            portal.close();
            return;
        }

        Runtime.getRuntime().addShutdownHook(new Thread(portal::close));
        System.out.println("SESCAM Portal Web activo en: " + url + " (Ctrl+C para detener)");
        Thread.currentThread().join();
    }
}
