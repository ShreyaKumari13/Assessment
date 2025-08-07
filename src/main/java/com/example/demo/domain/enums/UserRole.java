package com.example.demo.domain.enums;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Enumeration representing user roles in the ticketing system.
 * Defines permissions and access levels for different user types.
 */
public enum UserRole {
    CUSTOMER(Set.of(
            Permission.TICKET_CREATE,
            Permission.TICKET_VIEW_OWN,
            Permission.TICKET_UPDATE_OWN,
            Permission.COMMENT_CREATE_OWN
    )),
    
    AGENT(Set.of(
            Permission.TICKET_CREATE,
            Permission.TICKET_VIEW_ASSIGNED,
            Permission.TICKET_VIEW_ALL,
            Permission.TICKET_UPDATE_ASSIGNED,
            Permission.TICKET_UPDATE_ALL,
            Permission.TICKET_ASSIGN_SELF,
            Permission.COMMENT_CREATE,
            Permission.COMMENT_VIEW,
            Permission.CATEGORY_VIEW
    )),
    
    ADMIN(Set.of(
            Permission.TICKET_CREATE,
            Permission.TICKET_VIEW_ALL,
            Permission.TICKET_UPDATE_ALL,
            Permission.TICKET_DELETE,
            Permission.TICKET_ASSIGN_ANY,
            Permission.USER_MANAGE,
            Permission.CATEGORY_MANAGE,
            Permission.COMMENT_CREATE,
            Permission.COMMENT_VIEW,
            Permission.COMMENT_DELETE,
            Permission.SYSTEM_ADMIN
    ));

    private final Set<Permission> permissions;

    UserRole(Set<Permission> permissions) {
        this.permissions = permissions;
    }

    public Set<Permission> getPermissions() {
        return permissions;
    }

    public Collection<? extends GrantedAuthority> getAuthorities() {
        Set<GrantedAuthority> authorities = permissions.stream()
                .map(permission -> new SimpleGrantedAuthority(permission.getPermission()))
                .collect(Collectors.toSet());

        // Add role-based authority for Spring Security's hasRole() method
        authorities.add(new SimpleGrantedAuthority("ROLE_" + this.name()));

        return authorities;
    }

    public boolean hasPermission(Permission permission) {
        return permissions.contains(permission);
    }

    /**
     * Enumeration of specific permissions in the system
     */
    public enum Permission {
        // Ticket permissions
        TICKET_CREATE("ticket:create"),
        TICKET_VIEW_OWN("ticket:view:own"),
        TICKET_VIEW_ASSIGNED("ticket:view:assigned"),
        TICKET_VIEW_ALL("ticket:view:all"),
        TICKET_UPDATE_OWN("ticket:update:own"),
        TICKET_UPDATE_ASSIGNED("ticket:update:assigned"),
        TICKET_UPDATE_ALL("ticket:update:all"),
        TICKET_DELETE("ticket:delete"),
        TICKET_ASSIGN_SELF("ticket:assign:self"),
        TICKET_ASSIGN_ANY("ticket:assign:any"),

        // Comment permissions
        COMMENT_CREATE("comment:create"),
        COMMENT_CREATE_OWN("comment:create:own"),
        COMMENT_VIEW("comment:view"),
        COMMENT_DELETE("comment:delete"),

        // Category permissions
        CATEGORY_VIEW("category:view"),
        CATEGORY_MANAGE("category:manage"),

        // User management
        USER_MANAGE("user:manage"),

        // System administration
        SYSTEM_ADMIN("system:admin");

        private final String permission;

        Permission(String permission) {
            this.permission = permission;
        }

        public String getPermission() {
            return permission;
        }
    }
}
