import { memo } from "react";
import { Home, Users, Map, User } from "lucide-react";
import logo from "@/assets/icons/travel_stories_icon.svg";
import SidebarShell from "./SidebarShell";

const navItems = [
    { name: "Explore", path: "/user", icon: Home },
    { name: "Community", path: "/user/community", icon: Users },
    { name: "My Itineraries", path: "/user/itineraries", icon: Map },
    { name: "Profile", path: "/user/profile", icon: User },
];

function Sidebar({ user, onLogout, onNavigate }) {
    return (
        <SidebarShell
            brand={
                <img
                    src={logo}
                    alt=""
                    className="h-7 w-7 flex-shrink-0"
                    aria-hidden="true"
                />
            }
            navItems={navItems}
            ariaLabel="Primary navigation"
            rootPath="/user"
            user={user}
            onLogout={onLogout}
            onNavigate={onNavigate}
        />
    );
}

export default memo(Sidebar);
