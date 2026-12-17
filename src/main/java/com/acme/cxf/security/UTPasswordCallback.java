package com.acme.cxf.security;

import org.apache.wss4j.common.ext.WSPasswordCallback;

import javax.security.auth.callback.Callback;
import javax.security.auth.callback.CallbackHandler;
import javax.security.auth.callback.UnsupportedCallbackException;
import java.io.IOException;
import java.util.Map;

/**
 * Callback WSS4J utilisé pour valider un UsernameToken côté serveur
 * et pour fournir le mot de passe côté client.
 *
 * La map associe un identifiant utilisateur à son mot de passe.
 */
public class UTPasswordCallback implements CallbackHandler {

    private final Map<String, String> users;

    public UTPasswordCallback(Map<String, String> users) {
        this.users = Map.copyOf(users);
    }

    @Override
    public void handle(Callback[] callbacks) throws IOException, UnsupportedCallbackException {
        for (Callback callback : callbacks) {
            if (callback instanceof WSPasswordCallback passwordCallback) {
                String password = users.get(passwordCallback.getIdentifier());
                if (password == null) {
                    throw new UnsupportedCallbackException(callback,
                            "Utilisateur inconnu : " + passwordCallback.getIdentifier());
                }
                passwordCallback.setPassword(password);
            } else {
                throw new UnsupportedCallbackException(callback, "Callback non supporté : " + callback);
            }
        }
    }
}
