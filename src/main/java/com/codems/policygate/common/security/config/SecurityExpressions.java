package com.codems.policygate.common.security.config;

public final class SecurityExpressions {

    public static final String HAS_ROLE_CREATE = "hasAuthority('ROLE_CREATE')";
    public static final String HAS_ROLE_UPDATE = "hasAuthority('ROLE_UPDATE')";
    public static final String HAS_ROLE_READ = "hasAuthority('ROLE_READ')";
    public static final String HAS_PERMISSION_CREATE = "hasAuthority('PERMISSION_CREATE')";
    public static final String HAS_PERMISSION_UPDATE = "hasAuthority('PERMISSION_UPDATE')";
    public static final String HAS_PERMISSION_READ = "hasAuthority('PERMISSION_READ')";
    public static final String HAS_USER_ROLE_ASSIGN = "hasAuthority('USER_ROLE_ASSIGN')";
    public static final String HAS_USER_ROLE_REVOKE = "hasAuthority('USER_ROLE_REVOKE')";
    public static final String HAS_ROLE_PERMISSION_ASSIGN = "hasAuthority('ROLE_PERMISSION_ASSIGN')";
    public static final String HAS_ROLE_PERMISSION_REVOKE = "hasAuthority('ROLE_PERMISSION_REVOKE')";
    public static final String HAS_AUDIT_LOG_READ = "hasAuthority('AUDIT_LOG_READ')";

    private SecurityExpressions() {
    }
}
