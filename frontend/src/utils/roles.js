/**
 * Roles are stored as free-form strings, so compare them case-insensitively
 * ("admin", "Admin" and "ADMIN" are the same role).
 */
export const normalizeRole = (role) =>
    typeof role === "string" ? role.trim().toLowerCase() : "";

export const hasRole = (user, role) =>
    normalizeRole(user?.role) === normalizeRole(role);
