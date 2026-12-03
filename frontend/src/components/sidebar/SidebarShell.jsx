import { memo, useMemo } from "react";
import { NavLink } from "react-router-dom";
import { LogOut } from "lucide-react";
import { Avatar, AvatarImage, AvatarFallback } from "@/components/ui/avatar";

/**
 * Shared navigation panel used by both the user and admin sidebars.
 * Renders brand, primary navigation, and the signed-in user with sign out.
 */
function SidebarShell({
    brand,
    subtitle,
    navItems,
    ariaLabel,
    rootPath,
    user,
    roleLabel,
    fallbackInitial = "U",
    onLogout,
    onNavigate,
}) {
    const imageUrl = useMemo(
        () =>
            `${import.meta.env.VITE_API_BASE_URL}/users/${user?.userId}/profilePicture`,
        [user?.userId],
    );

    return (
        <div className="flex h-full w-full flex-col justify-between bg-primary px-4 py-6 text-primary-foreground">
            <div>
                <div className="mb-4 border-b border-white/10 px-2 pb-5">
                    <div className="flex items-center gap-2.5">
                        {brand}
                        <div className="min-w-0">
                            <span className="block truncate font-primary text-xl font-bold leading-tight tracking-tight">
                                Travel Stories
                            </span>
                            {subtitle && (
                                <p className="text-[11px] font-medium uppercase tracking-widest text-primary-foreground/60">
                                    {subtitle}
                                </p>
                            )}
                        </div>
                    </div>
                </div>

                <nav className="space-y-1" aria-label={ariaLabel}>
                    {navItems.map((item) => {
                        const Icon = item.icon;
                        return (
                            <NavLink
                                key={item.name}
                                to={item.path}
                                end={item.path === rootPath}
                                onClick={onNavigate}
                                className={({ isActive }) =>
                                    `flex items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium transition-colors ${
                                        isActive
                                            ? "bg-secondary text-secondary-foreground"
                                            : "text-primary-foreground/75 hover:bg-white/10 hover:text-primary-foreground"
                                    }`
                                }
                            >
                                <Icon size={16} aria-hidden="true" />
                                <span className="truncate">{item.name}</span>
                            </NavLink>
                        );
                    })}
                </nav>
            </div>

            <div className="border-t border-white/10 pt-4">
                <div className="mb-3 flex items-center gap-3 px-2">
                    <Avatar className="h-9 w-9 flex-shrink-0 ring-2 ring-white/20">
                        <AvatarImage src={imageUrl} alt={user?.username} />
                        <AvatarFallback className="bg-white/10 text-xs font-semibold text-primary-foreground">
                            {user?.username?.[0]?.toUpperCase() || fallbackInitial}
                        </AvatarFallback>
                    </Avatar>
                    <div className="min-w-0">
                        <p className="truncate text-sm font-semibold">
                            {user?.username}
                        </p>
                        {roleLabel && (
                            <p className="text-[11px] font-medium text-primary-foreground/60">
                                {roleLabel}
                            </p>
                        )}
                    </div>
                </div>

                <button
                    type="button"
                    onClick={onLogout}
                    className="flex w-full items-center gap-2.5 rounded-xl px-3 py-2.5 text-sm font-medium text-primary-foreground/75 transition-colors hover:bg-white/10 hover:text-primary-foreground"
                >
                    <LogOut size={16} aria-hidden="true" />
                    Sign out
                </button>
            </div>
        </div>
    );
}

export default memo(SidebarShell);
