package com.kyoulho.keycloak.audit;

import org.keycloak.events.Event;
import org.keycloak.events.EventListenerProvider;
import org.keycloak.events.EventType;
import org.keycloak.events.admin.AdminEvent;
import org.keycloak.events.admin.OperationType;
import org.keycloak.events.admin.ResourceType;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.models.UserModel;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public class AuditAttrListener implements EventListenerProvider {
    private final String attrLastLoginAt;
    private final String attrPasswordChangedAt;

    private static final String DETAIL_CREDENTIAL_TYPE = "credential_type";
    private static final String TYPE_PASSWORD          = "password";

    private final KeycloakSession session;
    private final ZoneId zoneId;
    private final DateTimeFormatter formatter;

    public AuditAttrListener(KeycloakSession session, String attrLastLoginAt, String attrPasswordChangedAt) {
        this.session = session;
        this.attrLastLoginAt = attrLastLoginAt;
        this.attrPasswordChangedAt = attrPasswordChangedAt;
        
        // Configurable Timezone (default: Asia/Seoul)
        String tz = System.getenv("KC_AUDIT_TIMEZONE");
        if (tz == null || tz.isBlank()) {
            tz = "Asia/Seoul";
        }
        this.zoneId = ZoneId.of(tz);
        this.formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS");
    }

    @Override
    public void onEvent(Event e) {
        if (e == null || e.getRealmId() == null || e.getUserId() == null) return;

        RealmModel realm = session.realms().getRealm(e.getRealmId());
        if (realm == null) return;

        UserModel user = session.users().getUserById(realm, e.getUserId());
        if (user == null) return;

        long when = (e.getTime() > 0 ? e.getTime() : System.currentTimeMillis());
        String timestamp = formatTime(when);

        if (e.getType() == EventType.LOGIN) {
            user.setSingleAttribute(attrLastLoginAt, timestamp);
        } else if (e.getType() == EventType.UPDATE_CREDENTIAL) {
            Map<String, String> d = e.getDetails();
            String credType = d != null ? d.get(DETAIL_CREDENTIAL_TYPE) : null;
            if (TYPE_PASSWORD.equals(credType)) {
                user.setSingleAttribute(attrPasswordChangedAt, timestamp);
            }
        } else if (e.getType() == EventType.RESET_PASSWORD) {
            user.setSingleAttribute(attrPasswordChangedAt, timestamp);
        }
    }

    @Override
    public void onEvent(AdminEvent ae, boolean includeRepresentation) {
        if (ae == null || ae.getRealmId() == null) return;
        if (ae.getResourceType() != ResourceType.USER) return;

        String path = ae.getResourcePath(); // e.g., "users/{id}", "users/{id}/reset-password"
        if (path == null) return;

        RealmModel realm = session.realms().getRealm(ae.getRealmId());
        if (realm == null) return;

        String userId = extractUserId(path);
        if (userId == null) return;

        UserModel user = session.users().getUserById(realm, userId);
        if (user == null) return;

        long when = (ae.getTime() > 0 ? ae.getTime() : System.currentTimeMillis());
        String timestamp = formatTime(when);

        if (ae.getOperationType() == OperationType.UPDATE && path.contains("reset-password")) {
            user.setSingleAttribute(attrPasswordChangedAt, timestamp);
        }
    }

    private String formatTime(long epochMs) {
        return Instant.ofEpochMilli(epochMs).atZone(zoneId).format(formatter);
    }

    private static String extractUserId(String resourcePath) {
        int i = resourcePath.indexOf("users/");
        if (i < 0) return null;
        String s = resourcePath.substring(i + "users/".length());
        int j = s.indexOf('/');
        return (j >= 0) ? s.substring(0, j) : s;
    }

    @Override
    public void close() { }
}
