package com.kyoulho.keycloak.audit;

import org.keycloak.Config;
import org.keycloak.events.EventListenerProvider;
import org.keycloak.events.EventListenerProviderFactory;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.KeycloakSessionFactory;

public class AuditAttrListenerFactory implements EventListenerProviderFactory {
    public static final String ID = "audit-attr-listener";

    private String lastLoginAttr = "last_login_at";
    private String pwdChangedAttr = "password_changed_at";

    @Override
    public EventListenerProvider create(KeycloakSession session) {
        return new AuditAttrListener(session, lastLoginAttr, pwdChangedAttr);
    }

    @Override
    public void init(Config.Scope config) {
        String login = config.get("last_login_attr");
        if (login != null && !login.isBlank()) {
            lastLoginAttr = login;
        }
        
        String pwd = config.get("pwd_changed_attr");
        if (pwd != null && !pwd.isBlank()) {
            pwdChangedAttr = pwd;
        }
    }

    @Override
    public void postInit(KeycloakSessionFactory factory) {
    }

    @Override
    public void close() {
    }

    @Override
    public String getId() {
        return ID;
    }
}
