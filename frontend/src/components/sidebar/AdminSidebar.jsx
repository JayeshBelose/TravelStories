import { memo } from "react";
import { LayoutDashboard, Users, Map, Shield } from "lucide-react";
import SidebarShell from "./SidebarShell";

const navItems = [
    { name: "Dashboard", path: "/admin", icon: LayoutDashboard },
    { name: "User Management", path: "/admin/user-management", icon: Users },
    {
        name: "Itinerary Management",
        path: "/admin/itinerary-management",
        icon: Map,
    },
];

function AdminSidebar({ user, onLogout, onNavigate }) {
    return (
        <SidebarShell
            brand={
                <div className="flex h-7 w-7 flex-shrink-0 items-center justify-center rounded-lg bg-secondary">
                    <Shield
                        size={15}
                        className="text-secondary-foreground"
                        aria-hidden="true"
                    />
                </div>
            }
            subtitle="Admin Panel"
            navItems={navItems}
            ariaLabel="Admin navigation"
            rootPath="/admin"
            user={user}
            roleLabel="Administrator"
            fallbackInitial="A"
            onLogout={onLogout}
            onNavigate={onNavigate}
        />
    );
}

export default memo(AdminSidebar);
