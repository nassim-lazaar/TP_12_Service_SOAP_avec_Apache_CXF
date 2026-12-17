package com.acme.cxf;

import java.io.IOException;
import java.net.ServerSocket;

/**
 * Trouve un port TCP libre pour les tests d'intégration.
 */
final class TestPorts {

    private TestPorts() {
    }

    static int findFreePort() throws IOException {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }
}
